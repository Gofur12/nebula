package dev.nebula.client.streamruntime;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/** Immutable filter rules for the Nebula stream pipeline. */
public record StreamChatRules(List<String> blockedUsers, List<String> blockedWords) {
    public StreamChatRules {
        blockedUsers = normalize(blockedUsers).stream().map(StreamChatRules::userKey)
                .filter(s -> !s.isEmpty()).distinct().toList();
        blockedWords = normalize(blockedWords);
    }

    public static StreamChatRules empty() {
        return new StreamChatRules(List.of(), List.of());
    }

    private static List<String> normalize(Collection<String> values) {
        if (values == null) return List.of();
        return values.stream().filter(Objects::nonNull).map(s -> s.trim().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty()).distinct().toList();
    }

    private static String userKey(String value) {
        String key = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        while (key.startsWith("@")) key = key.substring(1).trim();
        return key;
    }

    /** Reject blocked chat only; alerts and connection status remain intact. */
    public boolean accepts(StreamEventBus.Event event) {
        if (event.kind() != StreamEventBus.Kind.CHAT) return true;
        String user = userKey(event.user());
        if (blockedUsers.contains(user)) return false;
        String message = event.message();
        for (String word : blockedWords) {
            String left = Character.isLetterOrDigit(word.charAt(0)) ? "\\b" : "";
            String right = Character.isLetterOrDigit(word.charAt(word.length() - 1)) ? "\\b" : "";
            if (Pattern.compile(left + Pattern.quote(word) + right,
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(message).find()) return false;
        }
        return true;
    }
}
