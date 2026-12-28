package com.soundify.feature.bedwars.chat;

import java.util.regex.Pattern;

final class ChatSoundText {
   private static final Pattern CONTROL_CODES = Pattern.compile("(?i)\\u00a7[0-9a-fk-or]");

   private ChatSoundText() {
   }

   static String stripControlCodes(String var0) {
      return var0 == null ? "" : CONTROL_CODES.matcher(var0).replaceAll("");
   }
}
