package dev.nebula.client.streamruntime;

import java.util.ArrayDeque;
import java.util.List;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;

/** Client-tick-owned stream state; network adapters only publish to the bus. */
public final class StreamRuntime {
    private static final StreamRuntime INSTANCE = new StreamRuntime();
    private final StreamEventBus bus = new StreamEventBus(512);
    private final ArrayDeque<StreamEventBus.Event> history = new ArrayDeque<>();
    private final EnumMap<StreamEventBus.Platform, String> status =
            new EnumMap<>(StreamEventBus.Platform.class);
    private final ArrayDeque<CommandEvent> commands = new ArrayDeque<>();
    public record CommandEvent(StreamEventBus.Event event, StreamRequestParser.ParsedCommand command) {}
    private final java.util.LinkedHashSet<String> seenEvents = new java.util.LinkedHashSet<>();
    private long duplicates;
    private final StreamLiveTimer timer = new StreamLiveTimer();
    private final StreamRequestQueue requests = new StreamRequestQueue(200);
    private final StreamMetrics metrics = new StreamMetrics();
    private final StreamFeedbackQueue feedback = new StreamFeedbackQueue(64);
    private final StreamKnownUsers knownUsers = new StreamKnownUsers();
    private boolean running;
    private volatile java.util.function.Consumer<StreamEventBus.Event> sink = event -> {};

    /** Receives each accepted event on the client thread. */
    public void onAccepted(java.util.function.Consumer<StreamEventBus.Event> listener) {
        sink = java.util.Objects.requireNonNull(listener);
    }
    private StreamChatRules rules = StreamChatRules.empty();
    private long filtered;
    private long droppedCommands;
    private TimerPolicy timerPolicy = new TimerPolicy(false, List.of(), false, 1000, 0);
    public record TimerPolicy(boolean enabled, List<StreamLiveTimer.Tier> tiers,
                              boolean autoMultiple, long unitIdr, int unitSeconds) {
        public TimerPolicy { tiers = tiers == null ? List.of() : List.copyOf(tiers); }
    }
    public synchronized void setTimerPolicy(TimerPolicy policy) {
        timerPolicy = java.util.Objects.requireNonNull(policy);
    }

    private StreamRuntime() {}
    public static StreamRuntime get() { return INSTANCE; }

    public synchronized void start() {
        if (running) return;
        bus.clear();
        history.clear();
        commands.clear();
        status.clear();
        metrics.resetAll();
        feedback.clear();
        knownUsers.clear();
        requests.clear();
        timer.restore(1800000L, false, System.currentTimeMillis());
        seenEvents.clear();
        duplicates = 0;
        droppedCommands = 0;
        filtered = 0;
        running = true;
    }

    public synchronized void stop() {
        running = false;
        bus.clear();
        history.clear();
        commands.clear();
        status.clear();
        metrics.resetAll();
        feedback.clear();
        knownUsers.clear();
        requests.clear();
        timer.restore(1800000L, false, System.currentTimeMillis());
        seenEvents.clear();
        duplicates = 0;
        droppedCommands = 0;
        filtered = 0;
    }

    /** Safe for adapter threads. Events received while stopped are ignored. */
    public synchronized void publish(StreamEventBus.Event event) {
        if (running) bus.publish(event);
    }

    /** Call once per client tick from the client thread when integrated. */
    public synchronized void tick() {
        if (!running) return;
        timer.tick(System.currentTimeMillis(), timerPolicy.enabled());
        for (var event : bus.drain(64)) {
            if (event.kind() == StreamEventBus.Kind.STATUS) {
                status.put(event.platform(), event.message());
            } else {
                // IDs are scoped to platform and kind; anonymous events are not deduplicated.
                if (!event.id().isBlank()) {
                    String key = event.platform().name() + "|" + event.kind().name() + "|" + event.id();
                    if (!seenEvents.add(key)) { duplicates++; continue; }
                    if (seenEvents.size() > 1024) seenEvents.remove(seenEvents.iterator().next());
                }
                var result = rules.filter(event);
                if (result.blocked()) { filtered++; continue; }
                if (!result.message().equals(event.message())) {
                    event = new StreamEventBus.Event(event.platform(), event.kind(), event.id(),
                            event.user(), result.message(), event.amount(), event.timestampMs(),
                            event.role(), event.displayName(), event.avatarUrl(), event.detail());
                }
                // Role hints belong to the native runtime and are reset with the session.
                if (event.kind() == StreamEventBus.Kind.FOLLOW
                        || (event.kind() == StreamEventBus.Kind.CHAT
                        && (event.role() == PlatformRoleKind.SUB || event.role() == PlatformRoleKind.VIP))) {
                    knownUsers.follower(event.platform().name(), event.user(), event.displayName());
                }
                if (event.kind() == StreamEventBus.Kind.DONATION
                        || (event.kind() == StreamEventBus.Kind.CHAT && event.role() == PlatformRoleKind.DONOR)) {
                    knownUsers.gifter(event.platform().name(), event.user(), event.displayName(), parseIdr(event.amount()));
                }
                if (event.kind() == StreamEventBus.Kind.CHAT) metrics.incrementChatCount();
                if (event.kind() == StreamEventBus.Kind.DONATION) {
                    long amount = parseIdr(event.amount());
                    if (amount > 0) {
                        metrics.addDonationIdr(amount);
                        if (timerPolicy.enabled()) timer.donation(event.id().isBlank() ? "" : event.platform().name() + "|" + event.id(),
                                amount, event.displayName(), event.platform().name(), timerPolicy.tiers(),
                                timerPolicy.autoMultiple(), timerPolicy.unitIdr(), timerPolicy.unitSeconds());
                    }
                }
                var command = StreamRequestParser.parse(event);
                if (command != null) {
                    if (commands.size() == 200) { commands.removeFirst(); droppedCommands++; }
                    commands.addLast(new CommandEvent(event, command));
                }
                if (history.size() == 200) history.removeFirst();
                history.addLast(event);
                sink.accept(event);
            }
        }
    }

    /** Adapter contract: donation amounts are normalized integer IDR, not formatted currency. */
    private static long parseIdr(String value) {
        try { return Math.max(0L, Long.parseLong(value.trim())); }
        catch (NumberFormatException ex) { return 0L; }
    }

    /** Apply live settings without resetting the countdown or session metrics. */
    public synchronized void applySettings(StreamSettingsSnapshot settings) {
        if (settings == null) return;
        rules = settings.chatRules();
        timerPolicy = settings.timerPolicy();
    }

    /** Restore persisted timer state once after starting a session, not every tick. */
    public synchronized void restoreTimer(StreamLiveTimer.Snapshot state) {
        if (running && state != null) timer.restore(state, System.currentTimeMillis());
    }

    /** Replace rules atomically; callers supply a new immutable snapshot. */
    public synchronized void setChatRules(StreamChatRules rules) {
        this.rules = java.util.Objects.requireNonNull(rules);
    }

    public StreamLiveTimer timer() { return timer; }
    public StreamRequestQueue requests() { return requests; }
    public StreamMetrics metrics() { return metrics; }
    public StreamFeedbackQueue feedback() { return feedback; }
    public StreamKnownUsers knownUsers() { return knownUsers; }
    public synchronized StreamChatRules chatRules() { return rules; }
    public synchronized long filtered() { return filtered; }

    public synchronized boolean isRunning() { return running; }
    public synchronized List<StreamEventBus.Event> history() {
        return new ArrayList<>(history);
    }
    public synchronized Map<StreamEventBus.Platform, String> status() {
        return new EnumMap<>(status);
    }
    /** Parsed commands only; authorization and execution are handled by a future consumer. */
    public synchronized List<StreamRequestParser.ParsedCommand> drainCommands() {
        var result = new ArrayList<StreamRequestParser.ParsedCommand>();
        for (var item : commands) result.add(item.command());
        commands.clear();
        return result;
    }
    /** Drain commands with their originating event for role and platform checks.
     * Consumes the same queue as drainCommands(). */
    public synchronized List<CommandEvent> drainCommandEvents() {
        var result = new ArrayList<>(commands);
        commands.clear();
        return result;
    }
    public synchronized long duplicates() { return duplicates; }
    public synchronized long droppedCommands() { return droppedCommands; }
    public synchronized long dropped() { return bus.dropped(); }
}
