package dev.nebula.client.overlay;

import dev.nebulamusicmusic.lib.jaad.SampleBuffer;
import dev.nebulamusicmusic.lib.jaad.aac.Decoder;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4Container;
import dev.nebulamusicmusic.lib.jaad.mp4.MP4InputStream;
import dev.nebulamusicmusic.lib.jaad.mp4.api.AudioTrack;
import dev.nebulamusicmusic.lib.jaad.mp4.api.Frame;
import dev.nebulamusicmusic.lib.jaad.mp4.api.Type;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;

/** Audio AAC dari MP4 ke PCM 16-bit stereo: 4 byte sample rate, lalu sampel little-endian. */
final class AudioExtractor {
    private AudioExtractor() {}

    /** @return false jika video tidak punya audio. */
    static boolean extract(Path source, Path target, BooleanSupplier cancelled) throws Exception {
        try (RandomAccessFile file = new RandomAccessFile(source.toFile(), "r")) {
            MP4Container container = new MP4Container(MP4InputStream.open(file));
            var tracks = container.getMovie().getTracks(Type.AUDIO);
            if (tracks.isEmpty()) return false;
            AudioTrack track = (AudioTrack) tracks.get(0);
            Decoder decoder = Decoder.create(track.getDecoderSpecificInfo().getData());
            SampleBuffer buffer = new SampleBuffer();
            buffer.setBigEndian(false);
            long written = 0;
            int rate = 0;
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(target)))) {
                while (track.hasMoreFrames()) {
                    if (cancelled.getAsBoolean()) throw new IOException("Import dibatalkan");
                    Frame frame = track.readNextFrame();
                    if (frame == null) break;
                    decoder.decodeFrame(frame.getData(), buffer);
                    if (rate == 0) {
                        rate = buffer.getSampleRate();
                        out.writeInt(rate);
                    }
                    written += stereo(out, buffer.getData(), buffer.getChannels());
                    if (written > (long) rate * 4 * (long) VideoTranscoder.MAX_SECONDS) break;
                }
            }
            return written > 0;
        }
    }

    private static int stereo(OutputStream out, byte[] pcm, int channels) throws IOException {
        int frames = pcm.length / (channels * 2);
        byte[] data = new byte[frames * 4];
        for (int i = 0; i < frames; i++) {
            int left = i * channels * 2, right = channels == 1 ? left : left + 2;
            data[i * 4] = pcm[left];
            data[i * 4 + 1] = pcm[left + 1];
            data[i * 4 + 2] = pcm[right];
            data[i * 4 + 3] = pcm[right + 1];
        }
        out.write(data);
        return data.length;
    }
}
