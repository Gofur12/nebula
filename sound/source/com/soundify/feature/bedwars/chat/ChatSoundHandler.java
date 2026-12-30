package com.soundify.feature.bedwars.chat;

import net.minecraft.class_2561;
import net.minecraft.class_310;

public final class ChatSoundHandler {
   private final LocalPlayerChatSoundHandler localPlayerHandler;
   private final NormalChatSoundHandler normalChatHandler;
   private final class_310 mc = class_310.method_1551();
   private static final ChatSoundHandler INSTANCE = new ChatSoundHandler();

   private ChatSoundHandler() {
      this.localPlayerHandler = new LocalPlayerChatSoundHandler();
      this.normalChatHandler = new NormalChatSoundHandler();
   }

   private String getClientName() {
      return this.mc.field_1724 != null ? this.mc.field_1724.method_5477().getString() : this.mc.method_1548().method_1676();
   }

   public static ChatSoundHandler getInstance() {
      return INSTANCE;
   }

   public void onChatMessage(class_2561 var1) {
      String var2 = this.getClientName();
      if (!var2.isBlank()) {
         String var3 = var1.getString();
         this.localPlayerHandler.process(var3, var2);
         this.normalChatHandler.process(var3);
      }
   }
}
