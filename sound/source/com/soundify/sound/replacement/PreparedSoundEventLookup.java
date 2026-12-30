package com.soundify.sound.replacement;

import java.util.Map;
import net.minecraft.class_1146;
import net.minecraft.class_2960;

final class PreparedSoundEventLookup {
   private volatile Map<class_2960, class_1146> events = Map.of();
   private volatile long generation;

   synchronized boolean publish(long var1, Map<class_2960, class_1146> var3) {
      if (var1 != this.generation) {
         return false;
      }

      this.events = Map.copyOf(var3);
      return true;
   }

   long generation() {
      return this.generation;
   }

   boolean isEmpty() {
      return this.events.isEmpty();
   }

   synchronized void invalidate() {
      this.generation++;
      this.events = Map.of();
   }

   class_1146 get(class_2960 var1) {
      return var1 == null ? null : this.events.get(var1);
   }
}
