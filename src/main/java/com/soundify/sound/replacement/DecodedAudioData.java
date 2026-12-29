package com.soundify.sound.replacement;

import javax.sound.sampled.AudioFormat;

record DecodedAudioData(AudioFormat format, byte[] pcmData) {
}
