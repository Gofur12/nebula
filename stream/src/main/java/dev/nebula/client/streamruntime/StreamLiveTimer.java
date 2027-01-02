package dev.nebula.client.streamruntime;

import java.util.LinkedHashSet;
import java.util.List;

/** Client-tick countdown. Configuration and HUD are supplied by the caller. */
public final class StreamLiveTimer {
    public record Tier(long amountIdr, int addSeconds) {}
    private static final long MAX_MS = 359999000L;
    private final LinkedHashSet<String> seen = new LinkedHashSet<>();
    private long remainingMs = 1800000L, lastMs;
    private boolean running;
    private String lastDonor = "", lastSource = "";
    private long lastAmount;

    public synchronized void restore(long remaining, boolean active, long now) {
        remainingMs = Math.max(0, Math.min(MAX_MS, remaining));
        running = active && remainingMs > 0;
        lastMs = now;
        seen.clear();
        lastDonor = ""; lastSource = ""; lastAmount = 0;
    }

    public synchronized void tick(long now, boolean enabled) {
        long delta = lastMs <= 0 ? 0 : Math.max(0, Math.min(5000, now - lastMs));
        lastMs = now;
        if (running && enabled) {
            remainingMs = Math.max(0, remainingMs - delta);
            if (remainingMs == 0) running = false;
        }
    }

    /** Shared donation calculation for both the runtime and legacy HUD bridge. */
    public static int addedSeconds(long amountIdr, List<Tier> tiers, boolean autoMultiple,
                                   long unitIdr, int unitSeconds) {
        if (amountIdr <= 0) return 0;
        if (tiers != null) for (Tier tier : tiers) {
            if (tier != null && tier.amountIdr() == amountIdr && tier.addSeconds() > 0)
                return tier.addSeconds();
        }
        if (!autoMultiple || unitIdr <= 0 || unitSeconds <= 0) return 0;
        long seconds = Math.round((double) amountIdr / unitIdr * unitSeconds);
        if (seconds <= 0 && amountIdr >= unitIdr / 2) seconds = 1;
        return (int) Math.max(0, Math.min(86400L, seconds));
    }

    public synchronized boolean donation(String id, long amountIdr, String donor, String source,
                                          List<Tier> tiers, boolean autoMultiple,
                                          long unitIdr, int unitSeconds) {
        if (amountIdr <= 0) return false;
        if (id != null && !id.isBlank() && seen.contains(id)) return false;
        long seconds = addedSeconds(amountIdr, tiers, autoMultiple, unitIdr, unitSeconds);
        if (seconds <= 0) return false;
        if (id != null && !id.isBlank()) {
            seen.add(id);
            if (seen.size() > 256) seen.remove(seen.iterator().next());
        }
        remainingMs = Math.min(MAX_MS, remainingMs + Math.min(MAX_MS / 1000, seconds) * 1000);
        lastDonor = donor == null ? "" : donor;
        lastSource = source == null ? "" : source;
        lastAmount = amountIdr;
        return true;
    }

    public synchronized void setRunning(boolean value, long now) {
        running = value && remainingMs > 0; lastMs = now;
    }
    /** Atomic state for persistence; no live mutable references escape. */
    public record Snapshot(long remainingMs, boolean running, String lastDonor,
                           String lastSource, long lastAmount) {}
    /** Restore a persisted timer snapshot, without counting offline time. */
    public synchronized void restore(Snapshot state, long now) {
        if (state == null) return;
        restore(state.remainingMs(), state.running(), now);
        lastDonor = state.lastDonor() == null ? "" : state.lastDonor();
        lastSource = state.lastSource() == null ? "" : state.lastSource();
        lastAmount = Math.max(0L, state.lastAmount());
    }
    public synchronized Snapshot snapshot() {
        return new Snapshot(remainingMs, running, lastDonor, lastSource, lastAmount);
    }
    public synchronized long remainingMs() { return remainingMs; }
    public synchronized boolean running() { return running; }
    public synchronized String lastDonor() { return lastDonor; }
    public synchronized String lastSource() { return lastSource; }
    public synchronized long lastAmount() { return lastAmount; }
}
