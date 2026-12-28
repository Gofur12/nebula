package dev.nebula.client.font;

import java.util.ArrayList;
import java.util.List;

/** Fonts offered in the UI. All are SIL OFL 1.1. */
public enum NebulaFont {
    MODERN("nebula_modern", "Modern (Poppins)", Category.MODERN),
    FUTURISTIC("nebula_futuristic", "Futuristik (Oxanium)", Category.FUTURISTIC);

    public enum Category {
        MODERN("Modern"), FUTURISTIC("Futuristic");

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
        return MODERN;
    }

    public static List<NebulaFont> in(Category c) {
        List<NebulaFont> out = new ArrayList<>();
        for (NebulaFont f : values()) {
            if (f.category == c) out.add(f);
        }
        return out;
    }
}
