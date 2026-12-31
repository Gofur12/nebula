package dev.nebula.client.overlay;

import dev.nebula.client.overlay.jcodec.codecs.h264.H264Decoder;
import dev.nebula.client.overlay.jcodec.common.DemuxerTrack;
import dev.nebula.client.overlay.jcodec.common.DemuxerTrackMeta;
import dev.nebula.client.overlay.jcodec.common.io.NIOUtils;
import dev.nebula.client.overlay.jcodec.common.io.SeekableByteChannel;
import dev.nebula.client.overlay.jcodec.common.model.ColorSpace;
import dev.nebula.client.overlay.jcodec.common.model.Packet;
import dev.nebula.client.overlay.jcodec.common.model.Picture;
import dev.nebula.client.overlay.jcodec.containers.mp4.demuxer.MP4Demuxer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.PriorityQueue;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;

/**
 * Sekali saat import: MP4 H.264 didekode (JCodec, Java murni) lalu disimpan sebagai frame JPEG kecil.
 * Saat bermain, yang didekode hanya JPEG itu sehingga ringan di ponsel.
 */
public final class VideoTranscoder {
    public static final double MAX_SECONDS = 120;
    private static final int REORDER = 16;

    public interface JpegEncoder {
        byte[] encode(byte[] rgb, int width, int height) throws IOException;
    }

    private record Encoded(double pts, int order, byte[] jpeg) {}

    private VideoTranscoder() {}

    public static void transcode(Path source, Path target, int maxWidth, JpegEncoder encoder,
                                 DoubleConsumer progress, BooleanSupplier cancelled) throws IOException {
        try (SeekableByteChannel channel = NIOUtils.readableChannel(source.toFile());
             FrameCache.Writer writer = new FrameCache.Writer(target)) {
            MP4Demuxer demuxer = MP4Demuxer.createMP4Demuxer(channel);
            DemuxerTrack track = demuxer.getVideoTrack();
            if (track == null) throw new IOException("File tidak punya track video");
            DemuxerTrackMeta meta = track.getMeta();
            if (meta.getCodec() == null || !"H264".equalsIgnoreCase(meta.getCodec().name()))
                throw new IOException("Hanya MP4 H.264 yang didukung (file ini " + meta.getCodec() + ")");
            int total = meta.getTotalFrames();
            double seconds = meta.getTotalDuration();
            if (seconds > MAX_SECONDS) throw new IOException("Video terlalu panjang (maksimal " + (int) MAX_SECONDS + " detik)");
            int codedW = meta.getVideoCodecMeta().getSize().getWidth();
            int codedH = meta.getVideoCodecMeta().getSize().getHeight();
            if (codedW < 2 || codedH < 2 || (long) codedW * codedH > 1920L * 1088L)
                throw new IOException("Resolusi video maksimal 1920x1080 (file ini " + codedW + "x" + codedH + ")");
            H264Decoder decoder = H264Decoder.createH264DecoderFromCodecPrivate(meta.getCodecPrivate());

            PriorityQueue<Encoded> queue = new PriorityQueue<>((a, b) ->
                    a.pts != b.pts ? Double.compare(a.pts, b.pts) : Integer.compare(a.order, b.order));
            int outW = 0, outH = 0, done = 0;
            byte[] rgb = null;
            Packet packet;
            while ((packet = track.nextFrame()) != null) {
                if (cancelled.getAsBoolean()) throw new IOException("Import dibatalkan");
                Picture buffer = Picture.create((codedW + 15) & ~15, (codedH + 15) & ~15, ColorSpace.YUV420);
                Picture frame = decoder.decodeFrame(packet.getData(), buffer.getData());
                if (frame == null) continue;
                int w = Math.min(codedW, frame.getCroppedWidth()), h = Math.min(codedH, frame.getCroppedHeight());
                int step = Math.max(1, (w + maxWidth - 1) / maxWidth);
                if (rgb == null) {
                    outW = w / step;
                    outH = h / step;
                    rgb = new byte[outW * outH * 3];
                }
                toRgb(frame, rgb, outW, outH, step);
                queue.add(new Encoded(packet.getPtsD(), done, encoder.encode(rgb, outW, outH)));
                if (queue.size() > REORDER) writer.add(queue.poll().jpeg);
                done++;
                if (total > 0) progress.accept(Math.min(1.0, done / (double) total));
            }
            while (!queue.isEmpty()) writer.add(queue.poll().jpeg);
            if (writer.count() == 0) throw new IOException("Tidak ada frame yang bisa didekode");
            double fps = seconds > 0 ? writer.count() / seconds : 30;
            writer.finish(outW, outH, Math.max(1, Math.min(120, fps)));
        }
    }

    /** YUV420 (JCodec menyimpan nilai - 128) ke RGB, BT.709 untuk HD dan BT.601 untuk SD. */
    private static void toRgb(Picture frame, byte[] rgb, int outW, int outH, int step) {
        byte[] yp = frame.getPlaneData(0), up = frame.getPlaneData(1), vp = frame.getPlaneData(2);
        int yStride = frame.getPlaneWidth(0), cStride = frame.getPlaneWidth(1);
        int cropX = frame.getCrop() == null ? 0 : frame.getCrop().getX();
        int cropY = frame.getCrop() == null ? 0 : frame.getCrop().getY();
        boolean hd = outH * step > 576;
        int rv = hd ? 459 : 409, gu = hd ? 55 : 100, gv = hd ? 136 : 208, bu = hd ? 541 : 516;
        int box = Math.min(step, 2), o = 0;
        for (int y = 0; y < outH; y++) {
            int sy = cropY + y * step;
            for (int x = 0; x < outW; x++) {
                int sx = cropX + x * step;
                int luma = 0;
                for (int j = 0; j < box; j++)
                    for (int i = 0; i < box; i++) luma += yp[(sy + j) * yStride + sx + i] + 128;
                luma /= box * box;
                int c = (sy >> 1) * cStride + (sx >> 1);
                int l = 298 * (luma - 16) + 128, u = up[c], v = vp[c];
                rgb[o++] = clamp((l + rv * v) >> 8);
                rgb[o++] = clamp((l - gu * u - gv * v) >> 8);
                rgb[o++] = clamp((l + bu * u) >> 8);
            }
        }
    }

    private static byte clamp(int v) { return (byte) (v < 0 ? 0 : v > 255 ? 255 : v); }
}
