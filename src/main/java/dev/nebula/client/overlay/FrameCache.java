package dev.nebula.client.overlay;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Frame video berukuran kecil (JPEG) dalam satu file, dengan indeks di bagian akhir. */
public final class FrameCache implements AutoCloseable {
    private static final int MAGIC = 0x4E4F5631; // "NOV1"

    public final int width, height;
    public final double fps;
    private final long[] offsets;
    private final int[] sizes;
    private final RandomAccessFile file;

    private FrameCache(RandomAccessFile file, int width, int height, double fps, long[] offsets, int[] sizes) {
        this.file = file;
        this.width = width;
        this.height = height;
        this.fps = fps;
        this.offsets = offsets;
        this.sizes = sizes;
    }

    public int frames() { return offsets.length; }

    public double duration() { return offsets.length / fps; }

    public synchronized byte[] read(int index) throws IOException {
        byte[] data = new byte[sizes[index]];
        file.seek(offsets[index]);
        file.readFully(data);
        return data;
    }

    @Override
    public synchronized void close() throws IOException { file.close(); }

    public static FrameCache open(Path path) throws IOException {
        RandomAccessFile f = new RandomAccessFile(path.toFile(), "r");
        boolean ok = false;
        try {
            if (f.length() < 24) throw new IOException("Cache video rusak");
            f.seek(f.length() - 8);
            long index = f.readLong();
            f.seek(index);
            if (f.readInt() != MAGIC) throw new IOException("Cache video rusak");
            int w = f.readInt(), h = f.readInt();
            double fps = f.readDouble();
            int count = f.readInt();
            if (w < 1 || h < 1 || w > 4096 || h > 4096 || !(fps > 0) || count < 1 || count > 100_000)
                throw new IOException("Cache video rusak");
            long[] offsets = new long[count];
            int[] sizes = new int[count];
            for (int i = 0; i < count; i++) {
                offsets[i] = f.readLong();
                sizes[i] = f.readInt();
                if (sizes[i] < 1 || offsets[i] < 0 || offsets[i] + sizes[i] > index)
                    throw new IOException("Cache video rusak");
            }
            ok = true;
            return new FrameCache(f, w, h, fps, offsets, sizes);
        } finally {
            if (!ok) f.close();
        }
    }

    static final class Writer implements AutoCloseable {
        private final DataOutputStream out;
        private final List<long[]> index = new ArrayList<>();
        private long position;

        Writer(Path path) throws IOException {
            out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(path), 1 << 16));
        }

        void add(byte[] jpeg) throws IOException {
            out.write(jpeg);
            index.add(new long[] {position, jpeg.length});
            position += jpeg.length;
        }

        int count() { return index.size(); }

        void finish(int width, int height, double fps) throws IOException {
            out.writeInt(MAGIC);
            out.writeInt(width);
            out.writeInt(height);
            out.writeDouble(fps);
            out.writeInt(index.size());
            for (long[] e : index) {
                out.writeLong(e[0]);
                out.writeInt((int) e[1]);
            }
            out.writeLong(position);
        }

        @Override
        public void close() throws IOException { out.close(); }
    }
}
