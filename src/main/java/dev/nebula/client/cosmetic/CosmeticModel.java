package dev.nebula.client.cosmetic;

import java.io.IOException;

/**
 * One loaded cosmetic: parsed geometry plus the original texture bytes from its JSON. Pure data
 * (no Minecraft types); GPU texture registration lives in {@link CosmeticTextures}.
 */
public final class CosmeticModel {
    private final String id;
    private final String name;
    private final CosmeticCategory category;
    private final CosmeticGeometry geometry;
    private final byte[] png;
    private final int pngWidth, pngHeight;
    private final float defaultScale;
    private final String source;

    private CustomCosmeticAnimation customAnimation;
    private boolean emissive;
    private int tint = 0xFFFFFFFF;
    void setCustom(CustomCosmeticAnimation animation, boolean emissive, int tint) {
        this.customAnimation=animation; this.emissive=emissive; this.tint=tint;
    }
    CustomCosmeticAnimation customAnimation() { return customAnimation; }
    boolean emissive() { return emissive; }
    int tint() { return tint; }

    private PngCodec.Image preview;
    private boolean previewTried;
    private String previewError;

    public CosmeticModel(String id, String name, CosmeticCategory category, CosmeticGeometry geometry,
                         byte[] png, int pngWidth, int pngHeight, float defaultScale, String source) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.geometry = geometry;
        this.png = png;
        this.pngWidth = pngWidth;
        this.pngHeight = pngHeight;
        this.defaultScale = defaultScale;
        this.source = source;
    }

    /** Stable key, e.g. {@code Teddy/Teddy Bear Jaz}; used in saved configs. */
    public String id() { return id; }

    public String name() { return name; }

    public CosmeticCategory category() { return category; }

    public CosmeticGeometry geometry() { return geometry; }

    /** The original, unmodified PNG from the cosmetic JSON. */
    public byte[] png() { return png; }

    public int pngWidth() { return pngWidth; }

    public int pngHeight() { return pngHeight; }

    /** Scale the cosmetic author chose (the {@code scale} field of the JSON); 1.0 when absent. */
    public float defaultScale() { return defaultScale; }

    public String source() { return source; }

    public CosmeticTransform defaultTransform() {
        return new CosmeticTransform(defaultScale);
    }

    /** CPU copy of the texture for the software preview; null when it cannot be decoded. */
    public synchronized PngCodec.Image previewPixels() {
        if (!previewTried) {
            previewTried = true;
            try {
                preview = PngCodec.decode(png);
            } catch (IOException | RuntimeException e) {
                previewError = e.getMessage();
            }
        }
        return preview;
    }

    public String previewError() { return previewError; }
}
