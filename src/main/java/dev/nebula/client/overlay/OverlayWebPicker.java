package dev.nebula.client.overlay;

import dev.nebula.client.NebulaClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Pemilih file HP: membuka halaman kecil di browser HP, jadi yang muncul adalah galeri / file manager
 * Android sendiri. Server hanya mendengar di 127.0.0.1, memakai kunci acak, dan tutup sesudah satu file.
 */
final class OverlayWebPicker {
    private static final long MAX_BYTES = 300L * 1024 * 1024;
    private static final long LIFETIME_MS = 5 * 60_000L;

    private static ServerSocket server;
    private static String url = "";

    private OverlayWebPicker() {}

    /** Mengembalikan false kalau server lokal tidak bisa dibuat. */
    static synchronized boolean open() {
        close();
        try {
            server = new ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"));
            server.setSoTimeout(1000);
        } catch (IOException error) {
            NebulaClient.LOGGER.warn("Pemilih file lewat browser gagal dibuka", error);
            return false;
        }
        String key = UUID.randomUUID().toString().replace("-", "");
        url = "http://127.0.0.1:" + server.getLocalPort() + "/" + key;
        ServerSocket current = server;
        Thread thread = new Thread(() -> serve(current, key), "Nebula file picker");
        thread.setDaemon(true);
        thread.start();
        Minecraft.getInstance().keyboardHandler.setClipboard(url);
        try {
            Util.getPlatform().openUri(URI.create(url));
        } catch (RuntimeException error) {
            NebulaClient.LOGGER.warn("Browser tidak bisa dibuka", error);
        }
        return true;
    }

    static String url() { return url; }

    static synchronized void close() {
        url = "";
        if (server == null) return;
        try {
            server.close();
        } catch (IOException ignored) {
            // sudah tertutup
        }
        server = null;
    }

    private static void serve(ServerSocket socket, String key) {
        long end = System.currentTimeMillis() + LIFETIME_MS;
        while (!socket.isClosed() && System.currentTimeMillis() < end) {
            try (Socket client = socket.accept()) {
                client.setSoTimeout(30_000);
                if (handle(client, key)) break;
            } catch (SocketTimeoutException waiting) {
                // belum ada koneksi
            } catch (IOException | RuntimeException error) {
                if (!socket.isClosed()) NebulaClient.LOGGER.warn("Kiriman file gagal", error);
            }
        }
        synchronized (OverlayWebPicker.class) {
            if (server == socket) close();
        }
    }

    /** true kalau file sudah diterima. */
    private static boolean handle(Socket client, String key) throws IOException {
        InputStream in = new BufferedInputStream(client.getInputStream());
        OutputStream out = client.getOutputStream();
        String[] request = line(in).split(" ");
        long length = -1;
        for (String header = line(in); !header.isEmpty(); header = line(in)) {
            if (header.regionMatches(true, 0, "Content-Length:", 0, 15)) {
                length = Long.parseLong(header.substring(15).trim());
            }
        }
        if (request.length < 2) return false;
        String method = request[0], path = request[1];
        if (method.equals("GET") && path.equals("/" + key)) {
            reply(out, "200 OK", "text/html; charset=utf-8", PAGE);
            return false;
        }
        String prefix = "/" + key + "/up?name=";
        if (!method.equals("POST") || !path.startsWith(prefix)) {
            reply(out, "404 Not Found", "text/plain", "Tidak ada");
            return false;
        }
        String name = URLDecoder.decode(path.substring(prefix.length()), StandardCharsets.UTF_8)
                .replaceAll("[^\\p{L}\\p{N} ._()-]", "_");
        if (!OverlayImporter.supported(name) || length <= 0 || length > MAX_BYTES) {
            reply(out, "400 Bad Request", "text/plain", "Harus PNG, JPG, atau MP4 (maks 300 MB)");
            return false;
        }
        if (name.length() > 80) name = name.substring(name.length() - 80);
        Path folder = FabricLoader.getInstance().getConfigDir().resolve("nebula").resolve("overlays").resolve("import");
        Files.createDirectories(folder);
        Path part = folder.resolve("upload.part");
        try (OutputStream file = Files.newOutputStream(part)) {
            byte[] buffer = new byte[65536];
            long left = length;
            while (left > 0) {
                int read = in.read(buffer, 0, (int) Math.min(buffer.length, left));
                if (read < 0) throw new IOException("Kiriman terputus");
                file.write(buffer, 0, read);
                left -= read;
            }
        } catch (IOException error) {
            Files.deleteIfExists(part);
            throw error;
        }
        Path target = folder.resolve(name);
        Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
        reply(out, "200 OK", "text/plain; charset=utf-8", "Terkirim. Balik ke Minecraft.");
        Minecraft.getInstance().execute(() -> OverlayManager.importFile(target));
        return true;
    }

    private static String line(InputStream in) throws IOException {
        StringBuilder text = new StringBuilder();
        for (int c = in.read(); c >= 0 && c != '\n'; c = in.read()) {
            if (c != '\r') text.append((char) c);
            if (text.length() > 4096) throw new IOException("Permintaan terlalu panjang");
        }
        return text.toString();
    }

    private static void reply(OutputStream out, String status, String type, String body) throws IOException {
        byte[] data = body.getBytes(StandardCharsets.UTF_8);
        out.write(("HTTP/1.1 " + status + "\r\nContent-Type: " + type + "\r\nContent-Length: " + data.length
                + "\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(data);
        out.flush();
    }

    private static final String PAGE = """
            <!doctype html><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
            <title>Nebula Overlay</title>
            <body style="background:#141020;color:#fff;font:18px sans-serif;text-align:center;padding:32px">
            <p>Pilih gambar atau video buat overlay</p>
            <p><label style="display:inline-block;background:#7a5cf0;padding:16px 24px;border-radius:12px">
            Buka galeri / file<input id="f" type="file" accept="image/png,image/jpeg,video/mp4" hidden></label></p>
            <p id="s"></p>
            <script>
            f.onchange=async()=>{const x=f.files[0];if(!x)return;s.textContent='Mengirim...';
            try{const r=await fetch(location.pathname+'/up?name='+encodeURIComponent(x.name),{method:'POST',body:x});
            s.textContent=await r.text()}catch(e){s.textContent='Gagal mengirim. Coba lagi dari Minecraft.'}};
            </script>
            """;
}
