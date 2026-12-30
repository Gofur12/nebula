package dev.nebula.client.cosmetic;

import java.util.Locale;

/**
 * Cosmetic categories. The folder name matches the folder inside the cosmetic pack
 * ({@code Teddy/}, {@code Telinga/}, {@code Topi/}, {@code Anak Bebek/}).
 *
 * <p>All attach points are in Java model-space pixels (x+ = player's left, y+ = down, z+ = back),
 * measured from the pivot of the anchor part (head or body, both pivot at the neck).
 * {@code model*} is the point of the cosmetic that gets pinned to {@code player*}; scale and
 * rotation are applied around that point so resizing never makes the cosmetic drift away.
 */
public enum CosmeticCategory {
    // Sitting plush: its seat (model y = -1.5 px in Java space) rests on the player's right shoulder.
    KEPALA_CUSTOM("Kepala", "Kepala", Anchor.HEAD, 0f, 0f, 0f, 0f, 0f, 0f),
    SAYAP("Sayap", "Sayap", Anchor.BODY, 0f, 0f, 0f, 0f, 0f, 0f),
    EKOR("Ekor", "Ekor", Anchor.BODY, 0f, 0f, 0f, 0f, 0f, 0f),
    JUBAH("Jubah", "Jubah", Anchor.BODY, 0f, 0f, 0f, 0f, 0f, 0f),
    TEDDY("Teddy", "Teddy", Anchor.BODY, 0f, -1.5f, 0f, -6f, 0f, 0f),
    // Cat ears: the model's embedded head cube bottom (y_bedrock = 2) lines up with the vanilla head bottom.
    TELINGA("Telinga", "Telinga", Anchor.HEAD, 0f, -2f, 0f, 0f, 0f, 0f),
    // Sun hat: the crown bottom (y_bedrock = 1) sits 6 px above the neck, i.e. 2 px below the head top.
    TOPI("Topi", "Topi", Anchor.HEAD, 0f, -1f, 0f, 0f, -6f, 0f),
    // Duckling stands on the right shoulder.
    ANAK_BEBEK("Anak Bebek", "Anak Bebek", Anchor.BODY, 0f, 0f, 0f, -6f, 0f, 0f),
    KACAMATA("Kacamata", "Kacamata", Anchor.HEAD, 0f, -2f, 0f, 0f, 0f, 0f),
    // Baked head models and capes are already in head / body space, so no offset.
    KASA("Kasa", "Kasa", Anchor.HEAD, 0f, 0f, 0f, 0f, 0f, 0f),
    HEWAN("Hewan", "Hewan", Anchor.HEAD, 0f, 0f, 0f, 0f, 0f, 0f),
    CAPE_MINECRAFT("Cape MC", "Cape Minecraft", Anchor.BODY, 0f, 0f, 0f, 0f, 0f, 0f),
    CAPE_SKINPACK("Cape Skin", "Cape Skin Pack", Anchor.BODY, 0f, 0f, 0f, 0f, 0f, 0f);

    /** Premium cosmetic categories. */
    public boolean requiresPremium() {
        return this == SAYAP || this == EKOR || this == KEPALA_CUSTOM
                || this == TEDDY || this == JUBAH;
    }

    /** Only one cosmetic per slot can be worn. */
    public String slot() {
        return switch (this) {
            case TOPI, KASA, HEWAN, KEPALA_CUSTOM -> "head";
            case CAPE_MINECRAFT, CAPE_SKINPACK, JUBAH -> "cape";
            default -> name();
        };
    }

    public enum Anchor { HEAD, BODY }

    public final String label;
    public final String folder;
    public final Anchor anchor;
    public final float modelX, modelY, modelZ;
    public final float playerX, playerY, playerZ;

    CosmeticCategory(String label, String folder, Anchor anchor,
                     float mx, float my, float mz, float px, float py, float pz) {
        this.label = label;
        this.folder = folder;
        this.anchor = anchor;
        this.modelX = mx;
        this.modelY = my;
        this.modelZ = mz;
        this.playerX = px;
        this.playerY = py;
        this.playerZ = pz;
    }

    public static CosmeticCategory fromFolder(String folder) {
        if (folder == null) return null;
        String f = folder.trim().toLowerCase(Locale.ROOT);
        for (CosmeticCategory c : values()) {
            if (c.folder.toLowerCase(Locale.ROOT).equals(f) || c.name().toLowerCase(Locale.ROOT).equals(f)) return c;
        }
        return null;
    }
}
