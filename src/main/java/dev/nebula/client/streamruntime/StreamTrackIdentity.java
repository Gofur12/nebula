package dev.nebula.client.streamruntime;

import java.util.Locale;

public final class StreamTrackIdentity {
    private StreamTrackIdentity() {}

    public static boolean same(String videoA, String titleA, String artistA,
                               String videoB, String titleB, String artistB) {
        if (videoA != null && videoB != null && !videoA.isEmpty() && videoA.equalsIgnoreCase(videoB)) return true;
        String a = normalize(titleA), b = normalize(titleB);
        if (a.isEmpty() || !a.equals(b)) return false;
        String x = normalize(artistA), y = normalize(artistB);
        return x.isEmpty() || y.isEmpty() || x.equals(y);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
