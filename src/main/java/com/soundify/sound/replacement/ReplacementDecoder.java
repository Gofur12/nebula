package com.soundify.sound.replacement;

import net.minecraft.client.sounds.JOrbisAudioStream;
import dev.nebulamusicmusic.lib.dev.nebulamusic.lib.javazoom.jl.decoder.*;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.Locale;
import javax.sound.sampled.AudioFormat;

/** Decode supported local formats off the render thread into the common PCM cache. */
final class ReplacementDecoder {
    private static final int MAX_BYTES = 64 * 1024 * 1024;
    private ReplacementDecoder() {}

    static DecodedAudioData decode(Path path) throws IOException {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".wav")) return WaveAudioDecoder.decode(path);
        if (name.endsWith(".ogg")) return ogg(path);
        if (name.endsWith(".mp3")) return mp3(path);
        throw new IOException("Unsupported audio: " + path);
    }

    private static DecodedAudioData ogg(Path path) throws IOException {
        try (InputStream input = Files.newInputStream(path);
             JOrbisAudioStream stream = new JOrbisAudioStream(input)) {
            AudioFormat format = stream.getFormat();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            while (true) {
                ByteBuffer part = stream.read(8192);
                if (!part.hasRemaining()) break;
                if (out.size() + part.remaining() > MAX_BYTES) throw new IOException("Audio too large");
                byte[] bytes = new byte[part.remaining()];
                part.get(bytes);
                out.write(bytes);
            }
            return new DecodedAudioData(format, out.toByteArray());
        }
    }

    private static DecodedAudioData mp3(Path path) throws IOException {
        try (InputStream input = new BufferedInputStream(Files.newInputStream(path))) {
            Bitstream stream = new Bitstream(input);
            Decoder decoder = new Decoder();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            int rate = 0, channels = 0;
            try {
                Header header;
                while ((header = stream.readFrame()) != null) {
                    SampleBuffer samples = (SampleBuffer) decoder.decodeFrame(header, stream);
                    if (rate != 0 && (rate != samples.getSampleFrequency() || channels != samples.getChannelCount()))
                        throw new IOException("MP3 format changes within file");
                    rate = samples.getSampleFrequency();
                    channels = samples.getChannelCount();
                    int count = samples.getBufferLength();
                    if (out.size() + count * 2 > MAX_BYTES) throw new IOException("Audio too large");
                    short[] pcm = samples.getBuffer();
                    for (int i = 0; i < count; i++) {
                        out.write(pcm[i] & 255);
                        out.write((pcm[i] >>> 8) & 255);
                    }
                    stream.closeFrame();
                }
            } finally {
                stream.close();
            }
            if (rate <= 0 || channels < 1 || channels > 2) throw new IOException("Invalid MP3");
            return new DecodedAudioData(new AudioFormat(rate, 16, channels, true, false), out.toByteArray());
        } catch (JavaLayerException e) {
            throw new IOException("MP3 decoding failed", e);
        }
    }
}
