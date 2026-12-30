package dev.nebula.client.streamoverlay;

import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Desktop only. Never load this class on Android. */
public final class DesktopOverlayPicker {
    private DesktopOverlayPicker() {}
    public static CompletableFuture<Path> choose() {
        CompletableFuture<Path> result = new CompletableFuture<>();
        if (GraphicsEnvironment.isHeadless()) {
            result.completeExceptionally(new IllegalStateException("No desktop file picker"));
            return result;
        }
        EventQueue.invokeLater(() -> {
            try {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileFilter(new FileNameExtensionFilter("Overlay images and video", "png", "jpg", "jpeg", "mp4"));
                if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    Path path = chooser.getSelectedFile().toPath();
                    if (!Files.isRegularFile(path)) throw new java.io.IOException("Not a regular file");
                    result.complete(path);
                } else result.complete(null);
            } catch (Exception e) { result.completeExceptionally(e); }
        });
        return result;
    }
}
