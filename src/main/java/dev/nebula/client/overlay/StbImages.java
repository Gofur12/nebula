package dev.nebula.client.overlay;

import org.lwjgl.stb.STBIWriteCallback;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBImageWrite;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

/** Baca PNG/JPG dan tulis JPEG lewat stb bawaan Minecraft (NativeImage hanya menerima PNG). */
final class StbImages {
    record Image(int[] argb, int width, int height) {}

    private StbImages() {}

    static Image decode(byte[] file, int maxSide) throws IOException {
        ByteBuffer input = MemoryUtil.memAlloc(file.length);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            input.put(file).flip();
            IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), c = stack.mallocInt(1);
            if (!STBImage.stbi_info_from_memory(input, w, h, c))
                throw new IOException("Gambar tidak bisa dibaca");
            if ((long) w.get(0) * h.get(0) > 4096L * 4096L)
                throw new IOException("Gambar terlalu besar (maksimal 4096x4096)");
            ByteBuffer pixels = STBImage.stbi_load_from_memory(input, w, h, c, 4);
            if (pixels == null) throw new IOException("Gambar tidak bisa dibaca");
            try {
                return shrink(pixels, w.get(0), h.get(0), maxSide);
            } finally {
                STBImage.stbi_image_free(pixels);
            }
        } finally {
            MemoryUtil.memFree(input);
        }
    }

    private static Image shrink(ByteBuffer px, int w, int h, int maxSide) {
        int step = Math.max(1, (Math.max(w, h) + maxSide - 1) / maxSide);
        int ow = Math.max(1, w / step), oh = Math.max(1, h / step);
        int sw = Math.min(step, w), sh = Math.min(step, h);
        int[] out = new int[ow * oh];
        for (int y = 0; y < oh; y++) {
            for (int x = 0; x < ow; x++) {
                long r = 0, g = 0, b = 0, a = 0;
                for (int j = 0; j < sh; j++) {
                    for (int i = 0; i < sw; i++) {
                        int o = ((y * step + j) * w + x * step + i) * 4;
                        int al = px.get(o + 3) & 255;
                        r += (px.get(o) & 255) * al;
                        g += (px.get(o + 1) & 255) * al;
                        b += (px.get(o + 2) & 255) * al;
                        a += al;
                    }
                }
                if (a == 0) continue;
                out[y * ow + x] = (int) (a / (sw * sh)) << 24 | (int) (r / a) << 16 | (int) (g / a) << 8 | (int) (b / a);
            }
        }
        return new Image(out, ow, oh);
    }

    static byte[] jpeg(byte[] rgb, int w, int h) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(64 * 1024);
        ByteBuffer data = MemoryUtil.memAlloc(rgb.length);
        STBIWriteCallback callback = STBIWriteCallback.create((context, pointer, size) -> {
            byte[] chunk = new byte[size];
            MemoryUtil.memByteBuffer(pointer, size).get(chunk);
            out.write(chunk, 0, size);
        });
        try {
            data.put(rgb).flip();
            STBImageWrite.stbi_write_jpg_to_func(callback, 0L, w, h, 3, data, 88);
        } finally {
            callback.free();
            MemoryUtil.memFree(data);
        }
        if (out.size() == 0) throw new IOException("Gagal menulis frame");
        return out.toByteArray();
    }
}
