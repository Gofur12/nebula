package dev.nebula.client.font;

import java.util.ArrayList;
import java.util.List;

/** Fonts offered in the UI. All are SIL OFL 1.1. */
public enum NebulaFont {
    INTER("inter", "Inter", Category.MODERN),
    RIGHTEOUS("righteous", "Righteous", Category.FUTURISTIC),
    BEBAS("bebas", "Bebas", Category.MODERN),
    COMFORTAA("comfortaa", "Comfortaa", Category.MODERN),
    COURGETTE("courgette", "Courgette", Category.MODERN),
    DAMION("damion", "Damion", Category.MODERN),
    GRAND_HOTEL("grandhotel", "Grand Hotel", Category.MODERN),
    KAUSHAN("kaushan", "Kaushan Script", Category.MODERN),
    CAVEAT_BRUSH("caveatbrush", "Caveat Brush", Category.MODERN),
    FREDOKA("fredoka", "Fredoka", Category.MODERN),
    LOBSTER("lobster", "Lobster", Category.MODERN),
    LYRICSZYMUSCRIPT("lyricszymu_script", "LyricsZymu Script", Category.MODERN),
    MARCK("marck", "Marck Script", Category.MODERN),
    NORICAN("norican", "Norican", Category.MODERN),
    QUICKSAND("quicksand", "Quicksand", Category.MODERN),
    SYNE("syne", "Syne", Category.FUTURISTIC),
    YELLOWTAIL("yellowtail", "Yellowtail", Category.MODERN),
    YESTERYEAR("yesteryear", "Yesteryear", Category.MODERN),
    ROBOTO("roboto", "Roboto", Category.MODERN),
    POPPINS("poppins", "Poppins", Category.MODERN),
    MONTSERRAT("montserrat", "Montserrat", Category.MODERN),
    OUTFIT("outfit", "Outfit", Category.MODERN),
    OUTFIT_BOLD("outfit_bold", "Outfit Bold", Category.MODERN),
    PACIFICO("pacifico", "Pacifico", Category.MODERN),
    PLUS_JAKARTA("plusjakartasans", "Plus Jakarta Sans", Category.MODERN),
    MANROPE("manrope", "Manrope", Category.MODERN),
    URBANIST("urbanist", "Urbanist", Category.MODERN),
    SORA("sora", "Sora", Category.MODERN),

    ORBITRON("orbitron", "Orbitron", Category.FUTURISTIC),
    RAJDHANI("rajdhani", "Rajdhani", Category.FUTURISTIC),
    EXO2("exo2", "Exo 2", Category.FUTURISTIC),
    OXANIUM("oxanium", "Oxanium", Category.FUTURISTIC),
    SPACE_GROTESK("spacegrotesk", "Space Grotesk", Category.FUTURISTIC),
    AUDIOWIDE("audiowide", "Audiowide", Category.FUTURISTIC),

    JETBRAINS("jetbrainsmono", "JetBrains Mono", Category.MONOSPACE),
    FIRA_CODE("firacode", "Fira Code", Category.MONOSPACE),
    IBM_PLEX("ibmplexmono", "IBM Plex Mono", Category.MONOSPACE),
    SPACE_MONO("spacemono", "Space Mono", Category.MONOSPACE);

    public enum Category {
        MODERN("Modern"), FUTURISTIC("Futuristic"), MONOSPACE("Monospace");

        public final String label;

        Category(String label) {
            this.label = label;
        }
    }

    public final String id;
    public final String display;
    public final Category category;

    NebulaFont(String id, String display, Category category) {
        this.id = id;
        this.display = display;
        this.category = category;
    }

    public static NebulaFont byId(String id) {
        for (NebulaFont f : values()) {
            if (f.id.equals(id)) return f;
        }
        return INTER;
    }

    public static List<NebulaFont> in(Category c) {
        List<NebulaFont> out = new ArrayList<>();
        for (NebulaFont f : values()) {
            if (f.category == c) out.add(f);
        }
        return out;
    }
}
