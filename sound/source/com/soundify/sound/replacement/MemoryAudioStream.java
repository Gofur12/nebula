package com.soundify.sound.replacement;

import java.nio.ByteBuffer;
import javax.sound.sampled.AudioFormat;
import net.minecraft.class_4234;
import org.lwjgl.BufferUtils;

final class MemoryAudioStream implements class_4234 {
   private final boolean looping;
   private int offset;
   private byte[] pcm;
   private final AudioFormat format;

   MemoryAudioStream(AudioFormat var1, byte[] var2, boolean var3) {
      this.format = var1;
      this.pcm = var2;
      this.looping = var3;
   }

   public ByteBuffer method_19720(int var1) {
      if (this.pcm != null && this.pcm.length != 0 && (this.looping || this.offset < this.pcm.length)) {
         int var2 = Math.max(1, this.format.getFrameSize());
         int var3 = Math.max(var2, var1 - var1 % var2);
         if (!this.looping) {
            var3 = Math.min(var3, this.pcm.length - this.offset);
         }

         ByteBuffer var4 = BufferUtils.createByteBuffer(var3);

         while (var4.hasRemaining()) {
            if (this.offset == this.pcm.length) {
               this.offset = 0;
            }

            int var5 = Math.min(var4.remaining(), this.pcm.length - this.offset);
            var4.put(this.pcm, this.offset, var5);
            this.offset += var5;
         }

         var4.flip();
         return var4;
      } else {
         return BufferUtils.createByteBuffer(0);
      }
   }

   public AudioFormat method_19719() {
      return this.format;
   }

   public void close() {
      this.pcm = null;
   }
}
