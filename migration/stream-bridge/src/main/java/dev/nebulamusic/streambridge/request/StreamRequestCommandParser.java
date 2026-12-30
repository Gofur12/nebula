package dev.nebulamusicmusic.streambridge.request;

import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import java.util.Locale;

public final class StreamRequestCommandParser {
   private static final int MAX_QUERY_LEN = 120;

   private StreamRequestCommandParser() {
   }

   // Compatibility facade: parsing lives in the native Nebula stream runtime.
   private static ParsedCommand convert(dev.nebula.client.streamruntime.StreamRequestParser.ParsedCommand command) {
      if (command == null) return null;
      return new ParsedCommand(CommandType.valueOf(command.type.name()), command.command, command.query);
   }

   public static ParsedCommand parse(IncomingChatMessage message) {
      if (message == null) return null;
      String text = message.filteredMessage != null && !message.filteredMessage.isEmpty()
         ? message.filteredMessage : message.rawMessage;
      if (text == null || text.isBlank()) return null;
      text = text.trim();
      boolean donation = message.platform == StreamPlatform.SAWERIA || message.platform == StreamPlatform.SOCIABUZZ;
      if (donation && text.startsWith("[")) {
         int end = text.indexOf("] ");
         if (end > 0 && end + 2 < text.length()) text = text.substring(end + 2).trim();
      }
      var parsed = dev.nebula.client.streamruntime.StreamRequestParser.parseText(text);
      if (parsed != null) return convert(parsed);
      // Use the same parser for embedded commands without fabricating platform events.
      return convert(dev.nebula.client.streamruntime.StreamRequestParser.parseEmbedded(text, donation));
   }

   public static ParsedCommand parseControlCommand(String text) {
      return convert(dev.nebula.client.streamruntime.StreamRequestParser.parseControlCommand(text));
   }

   public static ParsedCommand parseText(String text) {
      return convert(dev.nebula.client.streamruntime.StreamRequestParser.parseText(text));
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
