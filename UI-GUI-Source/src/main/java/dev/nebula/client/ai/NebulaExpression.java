package dev.nebula.client.ai;

import java.util.Locale;

/** Lightweight presentation hints, not a diagnosis of the player's mood. */
public final class NebulaExpression {
    public enum Mood { NEUTRAL, HAPPY, PLAYFUL, CONCERNED, SURPRISED, THINKING }
    private static volatile Mood mood = Mood.NEUTRAL;
    private static volatile long until;
    private NebulaExpression() {}

    public static Mood current() {
        return System.currentTimeMillis() < until ? mood : Mood.NEUTRAL;
    }
    public static void update(String text) {
        if (text == null) return;
        String t = text.toLowerCase(Locale.ROOT);
        Mood next;
        if (contains(t, "sedih", "maaf", "kecewa", "sakit", "sorry", "sad", "hurt", "takut", "cemas"))
            next = Mood.CONCERNED;
        else if (contains(t, "wow", "astaga", "serius?", "kaget", "surprised", "amazing"))
            next = Mood.SURPRISED;
        else if (contains(t, "haha", "wkwk", "hehe", "lol", "joke", "bercanda"))
            next = Mood.PLAYFUL;
        else if (contains(t, "senang", "mantap", "hebat", "berhasil", "happy", "congrats", "selamat"))
            next = Mood.HAPPY;
        else next = Mood.NEUTRAL;
        mood = next;
        until = System.currentTimeMillis() + Math.min(20000L, Math.max(3500L, text.length() * 65L));
    }
    private static boolean contains(String text, String... words) {
        for (String word : words) if (text.contains(word)) return true;
        return false;
    }
}
