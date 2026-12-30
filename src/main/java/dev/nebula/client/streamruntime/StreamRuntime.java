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
    private boolean running;
    private StreamChatRules rules = StreamChatRules.empty();
    private long filtered;

    private StreamRuntime() {}
    public static StreamRuntime get() { return INSTANCE; }

    public synchronized void start() {
        if (running) return;
        bus.clear();
        history.clear();
        commands.clear();
        status.clear();
        metrics.resetAll();
        requests.clear();
        timer.restore(1800000L, false, System.currentTimeMillis());
        seenEvents.clear();
        duplicates = 0;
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
        requests.clear();
        timer.restore(1800000L, false, System.currentTimeMillis());
        seenEvents.clear();
        duplicates = 0;
    }

    /** Safe for adapter threads. Events received while stopped are ignored. */
    public synchronized void publish(StreamEventBus.Event event) {
        if (running) bus.publish(event);
    }

    /** Call once per client tick from the client thread when integrated. */
    public synchronized void tick() {
        if (!running) return;
        timer.tick(System.currentTimeMillis(), true);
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
                if (!rules.accepts(event)) { filtered++; continue; }
                if (event.kind() == StreamEventBus.Kind.CHAT) metrics.incrementChatCount();
                var command = StreamRequestParser.parse(event);
                if (command != null) {
                    if (commands.size() == 200) commands.removeFirst();
                    commands.addLast(new CommandEvent(event, command));
                }
                if (history.size() == 200) history.removeFirst();
                history.addLast(event);
            }
        }
    }

    /** Replace rules atomically; callers supply a new immutable snapshot. */
    public synchronized void setChatRules(StreamChatRules rules) {
        this.rules = java.util.Objects.requireNonNull(rules);
    }

    public StreamLiveTimer timer() { return timer; }
    public StreamRequestQueue requests() { return requests; }
    public StreamMetrics metrics() { return metrics; }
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
    public synchronized long dropped() { return bus.dropped(); }
}
