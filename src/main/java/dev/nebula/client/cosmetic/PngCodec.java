package dev.nebula.client.cosmetic;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * Minimal PNG decoder / encoder with no Minecraft or AWT dependency. The decoder is only used to
 * give the software preview its own copy of the cosmetic texture (the in-world renderer uses the
 * real texture registered with the texture manager). Supports non-interlaced 8-bit gray, gray+alpha,
 * RGB, palette and RGBA, including tRNS transparency.
 */
public final class PngCodec {
    public static final int MAX_DIM = 4096;

    public record Image(int width, int height, int[] argb) {}

    private PngCodec() {}

    public static boolean looksLikePng(byte[] b) {
        return b != null && b.length > 33 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A;
    }

    /** Reads only the IHDR size. */
    public static int[] size(byte[] png) throws IOException {
        if (!looksLikePng(png)) throw new IOException("Not a PNG file");
        int w = i32(png, 16), h = i32(png, 20);
        if (w <= 0 || h <= 0 || w > MAX_DIM || h > MAX_DIM) throw new IOException("Unsupported PNG size " + w + "x" + h);
        return new int[] {w, h};
    }

    public static Image decode(byte[] png) throws IOException {
        int[] wh = size(png);
        int w = wh[0], h = wh[1];
        int depth = png[24] & 0xFF, type = png[25] & 0xFF, interlace = png[28] & 0xFF;
        if (depth != 8) throw new IOException("Only 8-bit PNG textures are supported by the preview decoder");
        if (interlace != 0) throw new IOException("Interlaced PNG is not supported by the preview decoder");
        int channels = switch (type) {
            case 0 -> 1;
            case 2 -> 3;
            case 3 -> 1;
            case 4 -> 2;
            case 6 -> 4;
            default -> throw new IOException("Unsupported PNG colour type " + type);
        };
        ByteArrayOutputStream idat = new ByteArrayOutputStream();
        byte[] palette = null, trns = null;
        int pos = 8;
        while (pos + 12 <= png.length) {
            int len = i32(png, pos);
            if (len < 0 || pos + 12L + len > png.length) throw new IOException("Truncated PNG chunk");
            String name = new String(png, pos + 4, 4, java.nio.charset.StandardCharsets.ISO_8859_1);
            int data = pos + 8;
            switch (name) {
                case "IDAT" -> idat.write(png, data, len);
                case "PLTE" -> palette = java.util.Arrays.copyOfRange(png, data, data + len);
                case "tRNS" -> trns = java.util.Arrays.copyOfRange(png, data, data + len);
                default -> { }
            }
            if (name.equals("IEND")) break;
            pos = data + len + 4;
        }
        if (type == 3 && palette == null) throw new IOException("Palette PNG without PLTE");
        int stride = w * channels;
        long expected = (long) (stride + 1) * h;
        if (expected > 64L * 1024 * 1024) throw new IOException("PNG too large");
        byte[] raw = new byte[(int) expected];
        Inflater inf = new Inflater();
        try {
            inf.setInput(idat.toByteArray());
            int off = 0;
            while (off < raw.length) {
                int n = inf.inflate(raw, off, raw.length - off);
                if (n == 0 && (inf.finished() || inf.needsInput() || inf.needsDictionary())) break;
                off += n;
            }
            if (off != raw.length) throw new IOException("PNG image data is incomplete");
        } catch (DataFormatException e) {
            throw new IOException("Corrupt PNG data: " + e.getMessage(), e);
        } finally {
            inf.end();
        }
        byte[] cur = new byte[stride], prev = new byte[stride];
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            int base = y * (stride + 1);
            int filter = raw[base] & 0xFF;
            System.arraycopy(raw, base + 1, cur, 0, stride);
            unfilter(filter, cur, prev, channels);
            for (int x = 0; x < w; x++) {
                int o = x * channels;
                int a = 255, r, g, b;
                switch (type) {
                    case 0 -> {
                        r = g = b = cur[o] & 0xFF;
                        if (trns != null && trns.length >= 2 && r == (trns[1] & 0xFF)) a = 0;
                    }
                    case 2 -> {
                        r = cur[o] & 0xFF;
                        g = cur[o + 1] & 0xFF;
                        b = cur[o + 2] & 0xFF;
                        if (trns != null && trns.length >= 6 && r == (trns[1] & 0xFF)
                                && g == (trns[3] & 0xFF) && b == (trns[5] & 0xFF)) a = 0;
                    }
                    case 3 -> {
                        int idx = cur[o] & 0xFF;
                        if (idx * 3 + 2 >= palette.length) throw new IOException("Palette index out of range");
                        r = palette[idx * 3] & 0xFF;
                        g = palette[idx * 3 + 1] & 0xFF;
                        b = palette[idx * 3 + 2] & 0xFF;
                        if (trns != null && idx < trns.length) a = trns[idx] & 0xFF;
                    }
                    case 4 -> {
                        r = g = b = cur[o] & 0xFF;
                        a = cur[o + 1] & 0xFF;
                    }
                    default -> {
                        r = cur[o] & 0xFF;
                        g = cur[o + 1] & 0xFF;
                        b = cur[o + 2] & 0xFF;
                        a = cur[o + 3] & 0xFF;
                    }
                }
                out[y * w + x] = (a << 24) | (r << 16) | (g << 8) | b;
            }
            byte[] t = prev;
            prev = cur;
            cur = t;
        }
        return new Image(w, h, out);
    }

    private static void unfilter(int filter, byte[] cur, byte[] prev, int bpp) throws IOException {
        int n = cur.length;
        switch (filter) {
            case 0 -> { }
            case 1 -> {
                for (int i = bpp; i < n; i++) cur[i] = (byte) (cur[i] + cur[i - bpp]);
            }
            case 2 -> {
                for (int i = 0; i < n; i++) cur[i] = (byte) (cur[i] + prev[i]);
            }
            case 3 -> {
                for (int i = 0; i < n; i++) {
                    int left = i >= bpp ? cur[i - bpp] & 0xFF : 0;
                    cur[i] = (byte) (cur[i] + ((left + (prev[i] & 0xFF)) >> 1));
                }
            }
            case 4 -> {
                for (int i = 0; i < n; i++) {
                    int a = i >= bpp ? cur[i - bpp] & 0xFF : 0;
                    int b = prev[i] & 0xFF;
                    int c = i >= bpp ? prev[i - bpp] & 0xFF : 0;
                    int p = a + b - c;
                    int pa = Math.abs(p - a), pb = Math.abs(p - b), pc = Math.abs(p - c);
                    int pred = pa <= pb && pa <= pc ? a : (pb <= pc ? b : c);
                    cur[i] = (byte) (cur[i] + pred);
                }
            }
            default -> throw new IOException("Bad PNG filter type " + filter);
        }
    }

    /** Encodes ARGB pixels as an 8-bit RGBA PNG. */
    public static byte[] encodeRgba(int w, int h, int[] argb) {
        byte[] raw = new byte[(w * 4 + 1) * h];
        int p = 0;
        for (int y = 0; y < h; y++) {
            raw[p++] = 0;
            for (int x = 0; x < w; x++) {
                int c = argb[y * w + x];
                raw[p++] = (byte) (c >> 16);
                raw[p++] = (byte) (c >> 8);
                raw[p++] = (byte) c;
                raw[p++] = (byte) (c >>> 24);
            }
        }
        Deflater d = new Deflater(1);
        d.setInput(raw);
        d.finish();
        ByteArrayOutputStream z = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        while (!d.finished()) z.write(buf, 0, d.deflate(buf));
        d.end();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(new byte[] {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A}, 0, 8);
        byte[] ihdr = new byte[13];
        put32(ihdr, 0, w);
        put32(ihdr, 4, h);
        ihdr[8] = 8;
        ihdr[9] = 6;
        chunk(out, "IHDR", ihdr);
        chunk(out, "IDAT", z.toByteArray());
        chunk(out, "IEND", new byte[0]);
        return out.toByteArray();
    }

    private static void chunk(ByteArrayOutputStream out, String type, byte[] data) {
        byte[] len = new byte[4];
        put32(len, 0, data.length);
        out.write(len, 0, 4);
        byte[] t = type.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        out.write(t, 0, 4);
        out.write(data, 0, data.length);
        CRC32 crc = new CRC32();
        crc.update(t);
        crc.update(data);
        byte[] c = new byte[4];
        put32(c, 0, (int) crc.getValue());
        out.write(c, 0, 4);
    }

    private static int i32(byte[] b, int o) {
        return ((b[o] & 0xFF) << 24) | ((b[o + 1] & 0xFF) << 16) | ((b[o + 2] & 0xFF) << 8) | (b[o + 3] & 0xFF);
    }

    private static void put32(byte[] b, int o, int v) {
        b[o] = (byte) (v >>> 24);
        b[o + 1] = (byte) (v >>> 16);
        b[o + 2] = (byte) (v >>> 8);
        b[o + 3] = (byte) v;
    }
}
