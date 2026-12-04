package dev.nebula.server;

/** Offline checks for the shockwave sizing rules. Run with scripts/verify/run_shockwave_checks.sh. */
public final class ShockwaveMathCheck {
    private static int failures, checks;

    private static void eq(String label, int actual, int expected) {
        checks++;
        if (actual != expected) { failures++; System.out.println("FAIL " + label + ": expected " + expected + " got " + actual); }
    }

    private static void is(String label, boolean actual, boolean expected) {
        checks++;
        if (actual != expected) { failures++; System.out.println("FAIL " + label); }
    }

    public static void main(String[] args) {
        // Trigger threshold: at least 3 blocks.
        is("2.9 does not trigger", ShockwaveMath.triggers(2.9), false);
        is("3.0 triggers", ShockwaveMath.triggers(3.0), true);
        is("NaN never triggers", ShockwaveMath.triggers(Double.NaN), false);
        is("negative never triggers", ShockwaveMath.triggers(-5), false);

        // radius = min(5, (int)(d / 3))
        eq("radius 3", ShockwaveMath.radius(3.0, 5), 1);
        eq("radius 5.9", ShockwaveMath.radius(5.9, 5), 1);
        eq("radius 6", ShockwaveMath.radius(6.0, 5), 2);
        eq("radius 14.9", ShockwaveMath.radius(14.9, 5), 4);
        eq("radius 15", ShockwaveMath.radius(15.0, 5), 5);
        eq("radius capped at 5 for huge falls", ShockwaveMath.radius(500.0, 5), 5);
        eq("radius capped by user setting", ShockwaveMath.radius(40.0, 2), 2);
        eq("user setting above 5 cannot exceed the safety limit", ShockwaveMath.radius(40.0, 99), 5);

        // liftMax = min(4, (int)(d / 4))
        eq("lift 3 (no lift yet)", ShockwaveMath.liftMax(3.0, 4), 0);
        eq("lift 4", ShockwaveMath.liftMax(4.0, 4), 1);
        eq("lift 8", ShockwaveMath.liftMax(8.0, 4), 2);
        eq("lift 15.9", ShockwaveMath.liftMax(15.9, 4), 3);
        eq("lift 16", ShockwaveMath.liftMax(16.0, 4), 4);
        eq("lift capped at 4", ShockwaveMath.liftMax(500.0, 99), 4);
        eq("lift capped by user setting", ShockwaveMath.liftMax(500.0, 2), 2);

        // Centre rises highest; edge blocks do not rise.
        eq("centre lift", ShockwaveMath.liftAt(3, 0.0), 3);
        eq("one block out", ShockwaveMath.liftAt(3, 1.4), 2);
        eq("beyond lift range", ShockwaveMath.liftAt(3, 3.2) <= 0 ? 0 : 1, 0);

        System.out.println(checks + " checks, " + failures + " failure(s)");
        if (failures > 0) System.exit(1);
    }
}
