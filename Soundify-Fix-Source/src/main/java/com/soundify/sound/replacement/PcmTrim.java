package com.soundify.sound.replacement;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import javax.sound.sampled.AudioFormat;

/** Trim and fade signed 16-bit little-endian PCM without modifying the source. */
final class PcmTrim {
    private PcmTrim() {}

    static DecodedAudioData apply(DecodedAudioData source, float start, float end,
                                  float fadeInSeconds, float fadeOutSeconds) {
        AudioFormat f = source.format();
        int channels = f.getChannels();
        int frame = f.getFrameSize();
        if (!AudioFormat.Encoding.PCM_SIGNED.equals(f.getEncoding())
                || f.getSampleSizeInBits() != 16 || f.isBigEndian()
                || channels < 1 || frame != channels * 2 || !(f.getSampleRate() > 0)) {
            throw new IllegalArgumentException("Expected signed 16-bit little-endian PCM");
        }
        byte[] pcm = source.pcmData();
        int frames = pcm.length / frame;
        int first = Math.round(clamp(start, 0, 1) * frames);
        int last = Math.round(clamp(end, 0, 1) * frames);
        last = Math.max(first, last);
        byte[] result = Arrays.copyOfRange(pcm, first * frame, last * frame);
        int count = last - first;
        int in = Math.min(count, Math.round(clamp(fadeInSeconds, 0, 60) * f.getSampleRate()));
        int out = Math.min(count, Math.round(clamp(fadeOutSeconds, 0, 60) * f.getSampleRate()));
        ByteBuffer b = ByteBuffer.wrap(result).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < count; i++) {
            float gain = 1;
            if (in > 0 && i < in) gain *= (float) i / in;
            if (out > 0 && i >= count - out) gain *= (float) (count - 1 - i) / out;
            for (int c = 0; c < channels; c++) {
                int pos = i * frame + c * 2;
                b.putShort(pos, (short) Math.round(b.getShort(pos) * gain));
            }
        }
        return new DecodedAudioData(f, result);
    }

    private static float clamp(float value, float min, float max) {
        return Float.isFinite(value) ? Math.max(min, Math.min(max, value)) : min;
    }
}
