package com.soundify.feature.gui.hud;

import com.soundify.client.SoundifyClient;
import com.soundify.client.SoundifyClientScheduler;
import com.soundify.config.SoundifyConfig;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.replacement.ReplacementPackResources;
import com.soundify.sound.trigger.SoundTriggers;
import com.soundify.ui.config.ConfigI18n;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_638;

public final class JoinHintHandler {
   private static boolean pendingHint;
   private static class_638 scheduledLevel;
   private static int scheduleVersion;
   private static boolean pendingWorldJoinSound;

   private JoinHintHandler() {
   }

   public static void schedule() {
      pendingHint = SoundifyConfig.get().showJoinSuggestion();
      pendingWorldJoinSound = true;
      scheduledLevel = null;
      int var0 = ++scheduleVersion;
      SoundifyClientScheduler.schedule(1, () -> {
         class_310 var1 = class_310.method_1551();
         showWhenReady(var1, var0, 600);
      });
   }

   private static void showWhenReady(class_310 var0, int var1, int var2) {
      if (var1 == scheduleVersion && (pendingHint || pendingWorldJoinSound)) {
         class_638 var3 = var0.field_1687;
         if (var0.field_1724 != null && var3 != null) {
            if (scheduledLevel == null) {
               scheduledLevel = var3;
            } else if (var3 != scheduledLevel) {
               schedule();
               return;
            }

            if (pendingWorldJoinSound) {
               pendingWorldJoinSound = false;
               if (ReplacementPackResources.resourceGateOpen()) {
                  class_3414 var4 = SoundTriggers.get("world_join");
                  SoundPlayback.playUi(var4, 1.0F, 1.0F);
               }
            }

            if (pendingHint) {
               pendingHint = false;
               if (SoundifyConfig.get().showJoinSuggestion() && var0.field_1705 != null && var0.field_1705.method_1743() != null) {
                  var0.field_1705.method_1743().method_1812(hintMessage());
               }
            }
         } else {
            retry(var0, var1, var2);
         }
      }
   }

   private static void retry(class_310 var0, int var1, int var2) {
      if (var2 <= 0) {
         pendingHint = false;
         pendingWorldJoinSound = false;
      } else {
         SoundifyClientScheduler.schedule(1, () -> showWhenReady(var0, var1, var2 - 1));
      }
   }

   public static void markConfigOpened() {
      pendingHint = false;
   }

   private static class_2561 hintMessage() {
      return !ConfigI18n.vietnamese()
         ? class_2561.method_43470("[EchoniX] ")
            .method_27692(class_124.field_1065)
            .method_10852(class_2561.method_43470("Want to customize your sounds?").method_27692(class_124.field_1054))
            .method_10852(class_2561.method_43470("/echonix").method_27695(new class_124[]{class_124.field_1075, class_124.field_1067}))
            .method_10852(class_2561.method_43470(" or press ").method_27692(class_124.field_1054))
            .method_10852(SoundifyClient.openConfigKeyLabel().method_27661().method_27695(new class_124[]{class_124.field_1075, class_124.field_1067}))
            .method_10852(class_2561.method_43470(" to open the config!").method_27692(class_124.field_1054))
         : class_2561.method_43470("[EchoniX] ")
            .method_27692(class_124.field_1065)
            .method_10852(class_2561.method_43470("Bạn muốn điều chỉnh âm thanh theo ý mình?").method_27692(class_124.field_1054))
            .method_10852(class_2561.method_43470("/echonix").method_27695(new class_124[]{class_124.field_1075, class_124.field_1067}))
            .method_10852(class_2561.method_43470(" hoặc nhấn ").method_27692(class_124.field_1054))
            .method_10852(SoundifyClient.openConfigKeyLabel().method_27661().method_27695(new class_124[]{class_124.field_1075, class_124.field_1067}))
            .method_10852(class_2561.method_43470(" để thực hiện!").method_27692(class_124.field_1054));
   }
}
