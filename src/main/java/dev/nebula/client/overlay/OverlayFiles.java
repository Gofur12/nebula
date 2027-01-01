package dev.nebula.client.overlay;

import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.nio.file.Files;
import java.nio.file.Path;

/** Memilih file overlay: dialog sistem (Windows Explorer dll) di desktop, galeri / file manager di HP. */
final class OverlayFiles {
    private static volatile boolean dialogOpen;

    private OverlayFiles() {}

    static boolean android() {
        return System.getenv("ANDROID_ROOT") != null || Files.isDirectory(Path.of("/storage/emulated/0"));
    }

    static boolean busy() { return dialogOpen; }

    static void pick(OverlayScreen screen) {
        if (dialogOpen) return;
        if (android()) {
            // galeri / file manager Android lewat browser; penjelajah dalam game hanya cadangan
            if (!OverlayWebPicker.open()) Minecraft.getInstance().setScreen(new OverlayBrowserScreen(screen));
            return;
        }
        dialogOpen = true;
        Thread thread = new Thread(() -> {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer filters = stack.mallocPointer(4);
                for (String pattern : new String[] {"*.png", "*.jpg", "*.jpeg", "*.mp4"}) filters.put(stack.UTF8(pattern));
                filters.flip();
                String chosen = TinyFileDialogs.tinyfd_openFileDialog("Pilih overlay", "", filters,
                        "Gambar atau video (PNG, JPG, MP4)", false);
                if (chosen != null) {
                    Minecraft.getInstance().execute(() -> OverlayManager.importFile(Path.of(chosen)));
                }
            } catch (Throwable error) {
                NebulaClient.LOGGER.warn("Dialog file tidak tersedia", error);
                Minecraft.getInstance().execute(() -> {
                    if (Minecraft.getInstance().screen == screen) {
                        Minecraft.getInstance().setScreen(new OverlayBrowserScreen(screen));
                    }
                });
            } finally {
                dialogOpen = false;
            }
        }, "Nebula file dialog");
        thread.setDaemon(true);
        thread.start();
    }
}
