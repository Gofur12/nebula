package dev.nebula.client.ui.render;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Animated container textures bundled inside the mod. They live in the "nebula"
 * namespace, so they never show up in the resource pack menu; GuiGraphicsPackMixin
 * swaps them in while the Complete GUI Skin switch is on.
 */
public final class NebulaGuiPack {
    public static final int FRAMES = 24;
    private static final long FRAME_MS = 100L;

    public record Sheet(Identifier texture, int width, int height, int frames) {
        /** V offset of the current frame inside the vertical strip. */
        public int frameV() {
            long frame = (System.nanoTime() / 1_000_000L / FRAME_MS) % frames;
            return (int) frame * height;
        }
    }

    private static final Map<Identifier, Sheet> SHEETS = new HashMap<>();
    private static final Map<Identifier, Identifier> SPRITES = new HashMap<>();

    static {
        add("textures/gui/container/anvil.png", "anvil", 176, 166);
        add("textures/gui/container/beacon.png", "beacon", 230, 219);
        add("textures/gui/container/blast_furnace.png", "blast_furnace", 176, 166);
        add("textures/gui/container/brewing_stand.png", "brewing_stand", 176, 166);
        add("textures/gui/container/cartography_table.png", "cartography_table", 176, 166);
        add("textures/gui/container/crafter.png", "crafter", 176, 166);
        add("textures/gui/container/crafting_table.png", "crafting_table", 176, 166);
        add("textures/gui/container/creative_inventory/tab_inventory.png", "creative_inventory_tab_inventory", 195, 136);
        add("textures/gui/container/creative_inventory/tab_item_search.png", "creative_inventory_tab_item_search", 195, 136);
        add("textures/gui/container/creative_inventory/tab_items.png", "creative_inventory_tab_items", 195, 136);
        add("textures/gui/container/dispenser.png", "dispenser", 176, 166);
        add("textures/gui/container/enchanting_table.png", "enchanting_table", 176, 166);
        add("textures/gui/container/furnace.png", "furnace", 176, 166);
        add("textures/gui/container/generic_54.png", "generic_54", 176, 222);
        add("textures/gui/container/grindstone.png", "grindstone", 176, 166);
        add("textures/gui/container/hopper.png", "hopper", 176, 133);
        add("textures/gui/container/horse.png", "horse", 176, 166);
        // Survival inventory uses the procedural skin; avoid missing/invalid atlas frames.
        add("textures/gui/container/loom.png", "loom", 176, 166);
        add("textures/gui/container/nautilus.png", "nautilus", 176, 166);
        add("textures/gui/container/shulker_box.png", "shulker_box", 176, 166);
        add("textures/gui/container/smithing.png", "smithing", 176, 166);
        add("textures/gui/container/smoker.png", "smoker", 176, 166);
        add("textures/gui/container/stonecutter.png", "stonecutter", 176, 166);
        add("textures/gui/container/villager.png", "villager", 276, 166);

        // Recipe book: a single still frame on a 256x256 canvas.
        SHEETS.put(Identifier.fromNamespaceAndPath("minecraft", "textures/gui/recipe_book.png"),
                new Sheet(Identifier.fromNamespaceAndPath("nebula", "textures/gui/diorama/recipe_book.png"),
                        256, 256, 1));

        for (int i = 1; i <= 7; i++) {
            for (String kind : new String[] {"top_selected", "top_unselected", "bottom_selected", "bottom_unselected"}) {
                addSprite("container/creative_inventory/tab_" + kind + "_" + i);
            }
        }
        addSprite("container/creative_inventory/scroller");
        addSprite("container/creative_inventory/scroller_disabled");
        addSprite("recipe_book/button");
        addSprite("recipe_book/button_highlighted");
        addSprite("recipe_book/filter_disabled");
        addSprite("recipe_book/filter_disabled_highlighted");
        addSprite("recipe_book/filter_enabled");
        addSprite("recipe_book/filter_enabled_highlighted");
        addSprite("recipe_book/furnace_filter_disabled");
        addSprite("recipe_book/furnace_filter_disabled_highlighted");
        addSprite("recipe_book/furnace_filter_enabled");
        addSprite("recipe_book/furnace_filter_enabled_highlighted");
        addSprite("recipe_book/page_backward");
        addSprite("recipe_book/page_backward_highlighted");
        addSprite("recipe_book/page_forward");
        addSprite("recipe_book/page_forward_highlighted");
        addSprite("recipe_book/slot_craftable");
        addSprite("recipe_book/slot_many_craftable");
        addSprite("recipe_book/slot_many_uncraftable");
        addSprite("recipe_book/slot_uncraftable");
        addSprite("recipe_book/tab");
        addSprite("recipe_book/tab_selected");
    }

    private static void addSprite(String path) {
        SPRITES.put(Identifier.fromNamespaceAndPath("minecraft", path),
                Identifier.fromNamespaceAndPath("nebula", path));
    }

    /** Themed sprite while the skin is on, otherwise the original id. */
    public static Identifier sprite(Identifier original) {
        Identifier themed = SPRITES.get(original);
        return themed != null && active() ? themed : original;
    }

    private static void add(String vanillaPath, String name, int width, int height) {
        SHEETS.put(Identifier.fromNamespaceAndPath("minecraft", vanillaPath),
                new Sheet(Identifier.fromNamespaceAndPath("nebula", "textures/gui/diorama/" + name + ".png"),
                        width, height, FRAMES));
    }

    public static boolean active() {
        NebulaConfig config = NebulaConfig.get();
        return config != null && config.menuSkin && config.inventorySkinEnabled;
    }

    /** Replacement for a vanilla container texture, or null to leave it alone. */
    public static Sheet replacement(Identifier original) {
        Sheet sheet = SHEETS.get(original);
        return sheet != null && active() ? sheet : null;
    }

    private NebulaGuiPack() {}
}
