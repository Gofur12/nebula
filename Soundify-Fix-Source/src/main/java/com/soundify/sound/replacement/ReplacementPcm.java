package com.soundify.sound.replacement;

import com.mojang.blaze3d.audio.SoundBuffer;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;

public final class ReplacementPcm {
    private ReplacementPcm() {}
    public static SoundBuffer buffer(Path path) throws IOException {
        DecodedAudioData data = WaveAudioDecoder.decode(path);
        ByteBuffer bytes = ByteBuffer.allocateDirect(data.pcmData().length).order(ByteOrder.LITTLE_ENDIAN);
        bytes.put(data.pcmData()).flip();
        return new SoundBuffer(bytes, data.format());
    }
}
