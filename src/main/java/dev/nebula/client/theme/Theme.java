package dev.nebula.client.theme;

/** Colours are 0xRRGGBB. Alpha is applied by the renderer. */
public record Theme(String id, String name, int bgTop, int bgBottom, int accent, int accent2) {
    public static final int TEXT = 0xF4EEFF;
    public static final int TEXT_DIM = 0xA99BC7;
}
