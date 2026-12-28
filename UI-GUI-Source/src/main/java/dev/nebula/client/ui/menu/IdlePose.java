package dev.nebula.client.ui.menu;

/** Pose idle skin. Sudut dalam radian, bob dalam piksel model. */
public final class IdlePose {
    public float headX, headY, rightArmX, rightArmZ, leftArmX, leftArmZ, rightLegX, leftLegX, bob;

    public enum Mood { BREATHE, WAVE, LOOK, STRETCH, CHEER }

    private static final Mood[] CYCLE = {
        Mood.BREATHE, Mood.WAVE, Mood.BREATHE, Mood.LOOK, Mood.BREATHE, Mood.STRETCH
    };
    private static final float SECONDS = 4f;

    /** @param time detik sejak layar dibuka; @param cheerAge detik sejak dunia/server dipilih, negatif jika belum */
    public static IdlePose at(float time, float cheerAge) {
        boolean cheer = cheerAge >= 0 && cheerAge < 1.5f;
        Mood mood = cheer ? Mood.CHEER : CYCLE[(int) (time / SECONDS) % CYCLE.length];
        float local = cheer ? cheerAge / 1.5f : (time % SECONDS) / SECONDS;
        // bobot 0 -> 1 -> 0 supaya pergantian gerakan tidak patah
        float w = smooth(Math.min(1f, Math.min(local, 1f - local) * 4f));

        IdlePose p = new IdlePose();
        float breath = sin(time * 2f);
        p.bob = breath * 0.25f;
        p.rightArmZ = 0.08f + breath * 0.03f;
        p.leftArmZ = -p.rightArmZ;
        p.headX = sin(time * 0.9f) * 0.04f;

        switch (mood) {
            case WAVE -> {
                p.rightArmZ += w * (2.4f + sin(time * 9f) * 0.35f);
                p.headY += w * 0.2f;
            }
            case LOOK -> p.headY += w * sin(local * 6.2832f) * 0.8f;
            case STRETCH -> {
                p.rightArmX -= w * 2.9f;
                p.leftArmX -= w * 2.9f;
                p.headX -= w * 0.35f;
            }
            case CHEER -> {
                p.rightArmZ += w * 2.6f;
                p.leftArmZ -= w * 2.6f;
                p.bob += w * Math.abs(sin(local * 9.4248f)) * 3f;
                p.rightLegX = w * 0.25f;
                p.leftLegX = -w * 0.25f;
            }
            default -> { }
        }
        return p;
    }

    private static float smooth(float x) { return x * x * (3f - 2f * x); }
    private static float sin(float x) { return (float) Math.sin(x); }
}
