package com.soundify.sound;

import com.soundify.mixin.client.audio.SoundManagerReloadInvoker;
import com.soundify.util.GuiScreenAdapter;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_156;
import net.minecraft.class_310;
import net.minecraft.class_3300;
import net.minecraft.class_3694;
import net.minecraft.class_425;

public final class SoundReloader {
   private static CompletableFuture<Void> current = CompletableFuture.completedFuture(null);

   private SoundReloader() {
   }

   public static CompletableFuture<Void> reloadSounds() {
      class_310 var0 = class_310.method_1551();
      if (GuiScreenAdapter.getOverlay(var0.field_1705) instanceof class_425) {
         return var0.method_1521();
      }

      current = current.<Object>handle((var0x, var1) -> null).thenComposeAsync(var1 -> startReload(var0), var0);
      return current;
   }

   private static CompletableFuture<Void> startReload(class_310 var0) {
      class_3300 var1 = var0.method_1478();
      SoundManagerReloadInvoker var2 = (SoundManagerReloadInvoker)var0.method_1483();
      return CompletableFuture.<Object>supplyAsync(() -> var2.soundify$prepare(var1, class_3694.field_16280), class_156.method_18349())
         .thenAcceptAsync(var2x -> var2.soundify$apply(var2x, var1, class_3694.field_16280), var0);
   }
}
