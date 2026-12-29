package com.soundify.sound.replacement;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import javax.sound.sampled.AudioFormat;

/** Writes a trimmed PCM WAV cache without exposing partially written files. */
final class TrimmedWaveCache {
    private TrimmedWaveCache() {}

    static void write(Path destination, DecodedAudioData audio) throws IOException {
        AudioFormat f = audio.format();
        byte[] pcm = audio.pcmData();
        int channels = f.getChannels();
        int frame = f.getFrameSize();
        float rate = f.getSampleRate();
        if (!AudioFormat.Encoding.PCM_SIGNED.equals(f.getEncoding()) || f.isBigEndian()
                || f.getSampleSizeInBits() != 16 || channels < 1 || channels > 2
                || frame != channels * 2 || !Float.isFinite(rate) || rate < 1
                || rate > 384000 || pcm.length % frame != 0 || pcm.length > Integer.MAX_VALUE - 36) {
            throw new IOException("Unsupported PCM format for WAV cache");
        }
        int sampleRate = Math.round(rate);
        ByteBuffer header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
        header.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + pcm.length);
        header.put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16);
        header.putShort((short) 1).putShort((short) channels).putInt(sampleRate);
        header.putInt(sampleRate * frame).putShort((short) frame).putShort((short) 16);
        header.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(pcm.length).flip();
        Path target = destination.toAbsolutePath().normalize();
        Files.createDirectories(target.getParent());
        Path temp = Files.createTempFile(target.getParent(), "soundify-", ".tmp");
        try {
            try (FileChannel out = FileChannel.open(temp, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
                while (header.hasRemaining()) out.write(header);
                ByteBuffer data = ByteBuffer.wrap(pcm);
                while (data.hasRemaining()) out.write(data);
            }
            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
