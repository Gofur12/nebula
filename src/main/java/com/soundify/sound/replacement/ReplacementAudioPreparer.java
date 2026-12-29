package com.soundify.sound.replacement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

/** Prepares local WAV replacements for the sound engine. Call off the render/audio thread. */
public final class ReplacementAudioPreparer {
    private ReplacementAudioPreparer() {}

    public static Path prepare(Path source, Path cacheDirectory, float start, float end,
                               float fadeInSeconds, float fadeOutSeconds) throws IOException {
        Path input = source.toAbsolutePath().normalize();
        BasicFileAttributes attrs = Files.readAttributes(input, BasicFileAttributes.class);
        if (!attrs.isRegularFile() || !Files.isReadable(input)) throw new IOException("Unreadable audio: " + input);
        if (!input.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".wav"))
            throw new IOException("Only WAV preparation is supported: " + input);
        if (!Float.isFinite(start) || !Float.isFinite(end) || !Float.isFinite(fadeInSeconds)
                || !Float.isFinite(fadeOutSeconds)) throw new IllegalArgumentException("Non-finite trim settings");
        String key = "wav-v1\n" + input + "\n" + attrs.size() + "\n" + attrs.lastModifiedTime()
                + "\n" + Float.toHexString(start) + "\n" + Float.toHexString(end)
                + "\n" + Float.toHexString(fadeInSeconds) + "\n" + Float.toHexString(fadeOutSeconds);
        Path output = cacheDirectory.toAbsolutePath().normalize().resolve(hash(key) + ".wav");
        if (Files.isRegularFile(output) && Files.size(output) > 44) return output;
        DecodedAudioData decoded = WaveAudioDecoder.decode(input);
        DecodedAudioData trimmed = PcmTrim.apply(decoded, start, end, fadeInSeconds, fadeOutSeconds);
        if (trimmed.pcmData().length == 0) throw new IOException("Trim produces empty audio");
        BasicFileAttributes after = Files.readAttributes(input, BasicFileAttributes.class);
        if (after.size() != attrs.size() || !after.lastModifiedTime().equals(attrs.lastModifiedTime()))
            throw new IOException("Audio changed during preparation: " + input);
        TrimmedWaveCache.write(output, trimmed);
        return output;
    }

    private static String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
