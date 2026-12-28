package dev.nebulamusicmusic.streambridge.request;

import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import java.util.Locale;

public final class StreamRequestCommandParser {
   private static final int MAX_QUERY_LEN = 120;

   private StreamRequestCommandParser() {
   }

   public static StreamRequestCommandParser.ParsedCommand parse(IncomingChatMessage var0) {
      if (var0 == null) {
         return null;
      }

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

         StreamRequestCommandParser.ParsedCommand var6 = parseControlCommand(var2);
         if (var6 != null) {
            return var6;
         }

         StreamRequestCommandParser.ParsedCommand var5 = parseText(var2);
         return var5 != null ? var5 : parseEmbeddedCommand(var2, var3);
      } else {
         return null;
      }
   }

   public static StreamRequestCommandParser.ParsedCommand parseControlCommand(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
         if (var1.equals("!wrongsong") || var1.equals("!cancel") || var1.equals("!batal")) {
            return new StreamRequestCommandParser.ParsedCommand(StreamRequestCommandParser.CommandType.CANCEL_OWN, var1, "");
         } else if (var1.equals("!skip") || var1.equals("!forceskip") || var1.equals("!lewati")) {
            return new StreamRequestCommandParser.ParsedCommand(StreamRequestCommandParser.CommandType.HOST_SKIP, var1, "");
         } else {
            return !var1.equals("!voteskip") && !var1.equals("!vote skip")
               ? null
               : new StreamRequestCommandParser.ParsedCommand(StreamRequestCommandParser.CommandType.VOTE_SKIP, var1, "");
         }
      } else {
         return null;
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
            }

            String var17 = var2.substring(var16).replaceAll("\\s+", " ").trim();
            String var18 = var17.replace("*", "").trim();
            if (var18.isEmpty()) {
               return null;
            }

            if (var17.length() > 120) {
               var17 = var17.substring(0, 120).trim();
            }

            return new StreamRequestCommandParser.ParsedCommand(StreamRequestCommandParser.CommandType.REQUEST, var6, var17);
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
      }

      String var1 = var0.trim();
      if (var1.isEmpty()) {
         return null;
      }

      StreamRequestCommandParser.ParsedCommand var2 = parseControlCommand(var1);
      if (var2 != null) {
         return var2;
      }

      String var3 = var1.toLowerCase(Locale.ROOT);
      String var4;
      byte var5;
      if (var3.startsWith("!sr") && var3.length() > 3 && Character.isWhitespace(var3.charAt(3))) {
         var4 = "!sr";
         var5 = 3;
      } else if (var3.startsWith("!request") && var3.length() > 8 && Character.isWhitespace(var3.charAt(8))) {
         var4 = "!request";
         var5 = 8;
      } else if (var3.startsWith("sr") && var3.length() > 2 && Character.isWhitespace(var3.charAt(2))) {
         var4 = "sr";
         var5 = 2;
      } else {
         if (!var3.startsWith("req") || var3.length() <= 3 || !Character.isWhitespace(var3.charAt(3))) {
            return null;
         }

         var4 = "req";
         var5 = 3;
      }

      if (var5 >= var1.length()) {
         return null;
      }

      String var6 = var1.substring(var5).replaceAll("\\s+", " ").trim();
      String var7 = var6.replace("*", "").trim();
      if (var7.isEmpty()) {
         return null;
      }

      if (var6.length() > 120) {
         var6 = var6.substring(0, 120).trim();
      }

      return new StreamRequestCommandParser.ParsedCommand(StreamRequestCommandParser.CommandType.REQUEST, var4, var6);
   }

   public enum CommandType {
      REQUEST,
      CANCEL_OWN,
      HOST_SKIP,
      VOTE_SKIP;
   }

   public static final class ParsedCommand {
      public final StreamRequestCommandParser.CommandType type;
      public final String command;
      public final String query;

      public ParsedCommand(String var1, String var2) {
         this(StreamRequestCommandParser.CommandType.REQUEST, var1, var2);
      }

      public ParsedCommand(StreamRequestCommandParser.CommandType var1, String var2, String var3) {
         this.type = var1 == null ? StreamRequestCommandParser.CommandType.REQUEST : var1;
         this.command = var2 == null ? "" : var2;
         this.query = var3 == null ? "" : var3;
      }
   }
}
