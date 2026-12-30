package dev.nebula.client.streamoverlay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Managed overlay assets and metadata. Construct with the platform's config directory.
 * File selection, playback and HUD rendering are separate integrations.
 */
public final class OverlayStore {
    public static final class Overlay {
        public String id, name, asset;
        public boolean enabled = true, locked, chroma, loop = true, autoplay = true, muted;
        public float x = .1f, y = .7f, width = .4f, height = .225f;
        public float scale = 1, opacity = 1, speed = 1, volume = 1;
        public int keyRgb = 0x00FF00;
        public float similarity = .22f, smoothness = .12f, spill = .65f, feather = .08f;
    }
    private final Path root, index;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final List<Overlay> entries = new ArrayList<>();
    private static final Type LIST = new TypeToken<ArrayList<Overlay>>() {}.getType();

    public OverlayStore(Path configDir) throws IOException {
        root = configDir.resolve("nebula").resolve("stream-overlays");
        Files.createDirectories(root);
        index = root.resolve("overlays.json");
        if (Files.exists(index)) {
            try (var reader = Files.newBufferedReader(index, StandardCharsets.UTF_8)) {
                List<Overlay> loaded = gson.fromJson(reader, LIST);
                if (loaded != null) entries.addAll(loaded);
            } catch (RuntimeException e) {
                throw new IOException("Invalid overlay index; original preserved", e);
            }
        }
    }
    public synchronized List<Overlay> entries() { return new ArrayList<>(entries); }

    /** Copy a selected file into managed storage; the original may subsequently move. */
    public synchronized Overlay importFile(InputStream input, String filename) throws IOException {
        String lower = filename.toLowerCase(java.util.Locale.ROOT);
        String ext = lower.endsWith(".png") ? ".png" : lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                ? ".jpg" : lower.endsWith(".mp4") ? ".mp4" : null;
        if (ext == null) throw new IOException("Unsupported overlay format");
        Overlay item = new Overlay();
        item.id = UUID.randomUUID().toString();
        item.name = filename;
        item.asset = item.id + ext;
        Path asset = root.resolve(item.asset);
        Files.copy(input, asset);
        entries.add(item);
        try { save(); } catch (IOException e) {
            entries.remove(item);
            Files.deleteIfExists(asset);
            throw e;
        }
        return item;
    }
    public synchronized Path asset(Overlay item) throws IOException {
        if (item == null || item.asset == null || !item.asset.matches("[0-9a-fA-F-]{36}\\.(png|jpg|mp4)"))
            throw new IOException("Invalid asset");
        return root.resolve(item.asset);
    }
    public synchronized boolean available(Overlay item) {
        try { return Files.isRegularFile(asset(item)); } catch (IOException e) { return false; }
    }
    public synchronized Overlay duplicate(Overlay original) throws IOException {
        try (InputStream in = Files.newInputStream(asset(original))) {
            Overlay copy = importFile(in, original.name);
            String id = copy.id, asset = copy.asset;
            Overlay settings = gson.fromJson(gson.toJson(original), Overlay.class);
            settings.id = id; settings.asset = asset; settings.name = original.name + " copy";
            entries.set(entries.indexOf(copy), settings);
            save();
            return settings;
        }
    }
    public synchronized void remove(Overlay item) throws IOException {
        int i = entries.indexOf(item);
        if (i < 0) return;
        Path asset = asset(item);
        entries.remove(i);
        try { save(); } catch (IOException e) { entries.add(i, item); throw e; }
        Files.deleteIfExists(asset);
    }
    /** List order is draw order (last is front). */
    public synchronized void reorder(Overlay item, boolean front) throws IOException {
        int i = entries.indexOf(item);
        if (i < 0) return;
        entries.remove(i);
        entries.add(front ? entries.size() : 0, item);
        try { save(); } catch (IOException e) { entries.remove(item); entries.add(i, item); throw e; }
    }
    public synchronized void save() throws IOException {
        Path tmp = Files.createTempFile(root, "overlays-", ".tmp");
        try {
            Files.writeString(tmp, gson.toJson(entries, LIST), StandardCharsets.UTF_8);
            try { Files.move(tmp, index, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException e) { Files.move(tmp, index, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(tmp); }
    }
}
