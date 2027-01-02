package dev.nebula.client.streamruntime;

import java.util.List;

/** Standalone regression checks; run with migration/stream-tests/run.sh. */
public final class StreamFoundationTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        var timer = new StreamLiveTimer();
        timer.restore(60_000, true, 1_000);
        timer.tick(2_000, true);
        check(timer.remainingMs() == 59_000, "countdown");
        timer.tick(3_000, false);
        check(timer.remainingMs() == 59_000, "disabled timer");
        var tiers = List.of(new StreamLiveTimer.Tier(10_000, 30));
        check(timer.donation("a", 10_000, "viewer", "test", tiers, false, 1000, 1), "donation");
        check(!timer.donation("a", 10_000, "viewer", "test", tiers, false, 1000, 1), "duplicate");
        check(timer.remainingMs() == 89_000, "tier seconds");
        var saved = timer.snapshot();
        timer.restore(saved, 50_000);
        timer.tick(51_000, true);
        check(timer.remainingMs() == 88_000, "restore excludes offline time");
        check(timer.lastDonor().equals("viewer"), "restore donor");
        check(StreamLiveTimer.addedSeconds(2000, List.of(), true, 1000, 5) == 10, "multiple");
        check(StreamBgmPolicy.select(List.of("a", "b"), "b", "a", x -> x, x -> true).equals("b"), "preferred");
        check(StreamBgmPolicy.select(List.of("a", "b"), "b", "a", x -> x, x -> x.equals("a")).equals("a"), "fallback");
        check(StreamBgmPolicy.nextIndex(-1, 3) == 2, "wrap");
        check(StreamBgmPolicy.nextIndex(0, 0) == -1, "empty");
        System.out.println("Stream foundation checks passed");
    }
}
