package Dev.lyricszymu.streambridge.request;

import Dev.lyricszymu.streambridge.pipeline.IncomingChatMessage;
import Dev.lyricszymu.streambridge.pipeline.StreamPlatform;
import java.util.Locale;

public final class StreamRequestCommandParser {
   private static final int MAX_QUERY_LEN = 120;

   private StreamRequestCommandParser() {
   }

   public static StreamRequestCommandParser.ParsedCommand parse(IncomingChatMessage var0) {
      if (var0 == null) {
         return null;
      } else {
         String var1 = var0.filteredMessage != null && !var0.filteredMessage.isEmpty() ? var0.filteredMessage : var0.rawMessage;
         if (var1 != null && !var1.isBlank()) {
            String var2 = var1.trim();
            boolean var3 = var0.platform == StreamPlatform.SAWERIA || var0.platform == StreamPlatform.SOCIABUZZ;
            if (var3 && var2.startsWith("[")) {
               int var4 = var2.indexOf("] ");
               if (var4 > 0 && var4 + 2 < var2.length()) {
                  var2 = var2.substring(var4 + 2).trim();
               }
            }

            StreamRequestCommandParser.ParsedCommand var5 = parseText(var2);
            return var5 != null ? var5 : parseEmbeddedCommand(var2, var3);
         } else {
            return null;
         }
      }
   }

   private static StreamRequestCommandParser.ParsedCommand parseEmbeddedCommand(String var0, boolean var1) {
      if (var0 != null && !var0.isBlank()) {
         String var2 = var0.trim();
         String var3 = var2.toLowerCase(Locale.ROOT);
         String[] var4 = var1 ? new String[]{"!request", "!sr", "req", "sr"} : new String[]{"!request", "!sr"};
         int var5 = -1;
         String var6 = null;

         for (String var10 : var4) {
            int var11 = 0;

            while (var11 < var3.length()) {
               int var12 = var3.indexOf(var10, var11);
               if (var12 < 0) {
                  break;
               }

               boolean var13 = var12 == 0
                  || Character.isWhitespace(var3.charAt(var12 - 1))
                  || var3.charAt(var12 - 1) == ','
                  || var3.charAt(var12 - 1) == '.'
                  || var3.charAt(var12 - 1) == ':';
               int var14 = var12 + var10.length();
               boolean var15 = var14 < var3.length() && Character.isWhitespace(var3.charAt(var14));
               if (var13 && var15) {
                  if (var5 < 0 || var12 < var5) {
                     var5 = var12;
                     var6 = var10;
                  }
                  break;
               }

               var11 = var12 + var10.length();
            }
         }

         if (var5 >= 0 && var6 != null) {
            int var16 = var5 + var6.length();
            if (var16 >= var2.length()) {
               return null;
            } else {
               String var17 = var2.substring(var16).replaceAll("\\s+", " ").trim();
               String var18 = var17.replace("*", "").trim();
               if (var18.isEmpty()) {
                  return null;
               } else {
                  if (var17.length() > 120) {
                     var17 = var17.substring(0, 120).trim();
                  }

                  return new StreamRequestCommandParser.ParsedCommand(var6, var17);
               }
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static StreamRequestCommandParser.ParsedCommand parseText(String var0) {
      if (var0 == null) {
         return null;
      } else {
         String var1 = var0.trim();
         if (var1.isEmpty()) {
            return null;
         } else {
            String var2 = var1.toLowerCase(Locale.ROOT);
            String var3;
            byte var4;
            if (var2.startsWith("!sr") && var2.length() > 3 && Character.isWhitespace(var2.charAt(3))) {
               var3 = "!sr";
               var4 = 3;
            } else if (var2.startsWith("!request") && var2.length() > 8 && Character.isWhitespace(var2.charAt(8))) {
               var3 = "!request";
               var4 = 8;
            } else if (var2.startsWith("sr") && var2.length() > 2 && Character.isWhitespace(var2.charAt(2))) {
               var3 = "sr";
               var4 = 2;
            } else {
               if (!var2.startsWith("req") || var2.length() <= 3 || !Character.isWhitespace(var2.charAt(3))) {
                  return null;
               }

               var3 = "req";
               var4 = 3;
            }

            if (var4 >= var1.length()) {
               return null;
            } else {
               String var5 = var1.substring(var4).replaceAll("\\s+", " ").trim();
               String var6 = var5.replace("*", "").trim();
               if (var6.isEmpty()) {
                  return null;
               } else {
                  if (var5.length() > 120) {
                     var5 = var5.substring(0, 120).trim();
                  }

                  return new StreamRequestCommandParser.ParsedCommand(var3, var5);
               }
            }
         }
      }
   }

   public static final class ParsedCommand {
      public final String command;
      public final String query;

      public ParsedCommand(String var1, String var2) {
         this.command = var1;
         this.query = var2;
      }
   }
}
