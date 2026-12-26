package dev.nebula.client.ui.menu;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.render.SpaceRenderer;
import dev.nebula.client.ui.render.SpaceScene;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

import java.nio.file.Files;
import java.nio.file.Path;

/** Pilihan background menu, disimpan di config/nebula_background.txt. */
public final class MenuBackgrounds {
    public enum Choice {
        SCENE("Adegan 3D", "scene"),
        PULSE("Badai Nebula", "pulse"),
        CYBER("Cyberspace", "cyber"),
        GALAXY("Pusaran Galaksi", "galaxy");

        public final String label;
        private final String file;

        Choice(String label, String file) {
            this.label = label;
            this.file = file;
        }

        /** Gambar kecil untuk kartu pilihan. */
        public Identifier thumbnail() {
            return Identifier.fromNamespaceAndPath("nebula", "textures/gui/bg/" + file + ".png");
        }
    }

    private static Choice current;

    private MenuBackgrounds() {}

    private static Path store() {
        return FabricLoader.getInstance().getConfigDir().resolve("nebula_background.txt");
    }

    public static Choice current() {
        if (current == null) {
            try {
                current = Choice.valueOf(Files.readString(store()).trim());
            } catch (Exception missing) {
                current = Choice.SCENE;
            }
        }
        return current;
    }

    public static void select(Choice choice) {
        current = choice;
        try {
            Files.writeString(store(), choice.name());
        } catch (Exception ignored) {
            // pilihan tetap berlaku sampai game ditutup
        }
    }

    /** Latar untuk layar pemilih: adegan 3D yang sama dengan title screen, gambar kalau shader gagal. */
    public static void draw(GuiGraphics g, int w, int h, long now) {
        Choice c = current();
        int look = c == Choice.SCENE ? SpaceScene.scene() : 3 + c.ordinal();
        float scale = Math.min(w / 620f, h / 320f);
        boolean plain = c == Choice.SCENE && look == 3;
        if (plain || !SpaceRenderer.draw((w - 620 * scale) / 2f + 84 * scale, (h - 320 * scale) / 2f + 264 * scale,
                scale, 0f, 0f, now, NebulaConfig.get().animations, look, SpaceScene.sincePet())) {
            VideoBackdrop.draw(g, w, h, c.thumbnail());
        }
    }
}
