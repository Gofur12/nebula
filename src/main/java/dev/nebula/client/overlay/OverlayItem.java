package dev.nebula.client.overlay;

/** Satu overlay beserta seluruh pengaturannya. Disimpan apa adanya ke overlays.json. */
public final class OverlayItem {
    public String id = "";
    public String name = "Overlay";
    /** Nama folder media di dalam config/nebula/overlays/media. Bisa dipakai bersama oleh duplikat. */
    public String media = "";
    public boolean video;
    public int mediaWidth = 16;
    public int mediaHeight = 9;
    public double duration;
    public boolean hasAudio;
    public boolean enabled = true;

    // Posisi (pojok kiri atas) dan ukuran sebagai pecahan layar, jadi aman di resolusi apa pun.
    public float x = 0.02f;
    public float y = 0.62f;
    public float width = 0.45f;
    public float height = 0.25f;
    public boolean keepAspect = true;
    public float opacity = 1f;
    public boolean locked;

    public boolean chroma;
    public int keyColor = 0x00FF00;
    public float similarity = 0.40f;
    public float smoothness = 0.10f;
    public float spill = 0.60f;
    public int feather = 1;

    public boolean loop = true;
    public float speed = 1f;
    public float volume = 0.8f;
    public boolean muted;
    public boolean autoPlay = true;

    public OverlayItem copy() {
        OverlayItem c = new OverlayItem();
        c.id = id; c.name = name; c.media = media; c.video = video; c.mediaWidth = mediaWidth; c.mediaHeight = mediaHeight; c.duration = duration; c.hasAudio = hasAudio; c.enabled = enabled;
        c.x = x; c.y = y; c.width = width; c.height = height; c.keepAspect = keepAspect;
        c.opacity = opacity; c.locked = locked;
        c.chroma = chroma; c.keyColor = keyColor; c.similarity = similarity; c.smoothness = smoothness;
        c.spill = spill; c.feather = feather;
        c.loop = loop; c.speed = speed; c.volume = volume; c.muted = muted; c.autoPlay = autoPlay;
        return c;
    }

    /** Nilai dari file JSON yang rusak atau diedit tangan dibawa kembali ke rentang aman. */
    public void sanitize() {
        if (name == null || name.isBlank()) name = "Overlay";
        if (media == null || !media.matches("[a-z0-9-]*")) media = "";
        if (id == null || id.isBlank()) id = java.util.UUID.randomUUID().toString();
        mediaWidth = Math.max(1, Math.min(8192, mediaWidth));
        mediaHeight = Math.max(1, Math.min(8192, mediaHeight));
        x = clamp(x, -0.5f, 0.98f, 0f);
        y = clamp(y, -0.5f, 0.98f, 0f);
        width = clamp(width, 0.03f, 2f, 0.45f);
        height = clamp(height, 0.03f, 2f, 0.25f);
        opacity = clamp(opacity, 0.05f, 1f, 1f);
        similarity = clamp(similarity, 0f, 1f, 0.4f);
        smoothness = clamp(smoothness, 0f, 1f, 0.1f);
        spill = clamp(spill, 0f, 1f, 0.6f);
        feather = Math.max(0, Math.min(4, feather));
        speed = clamp(speed, 0.25f, 2f, 1f);
        volume = clamp(volume, 0f, 1f, 0.8f);
        keyColor &= 0xFFFFFF;
    }

    private static float clamp(float v, float lo, float hi, float fallback) {
        return Float.isFinite(v) ? Math.max(lo, Math.min(hi, v)) : fallback;
    }
}
