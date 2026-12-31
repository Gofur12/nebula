package dev.nebula.client.streamruntime;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/** Immutable filter rules compiled once when settings are changed, not per chat event. */
public final class StreamChatRules {
    private static final int MAX_RULES = 128;
    private static final int MAX_WORD_LENGTH = 64;

    private final List<String> blockedUsers;
    private final List<String> blockedWords;
    private final List<Pattern> blockedWordPatterns;

    public StreamChatRules(List<String> blockedUsers, List<String> blockedWords) {
        this.blockedUsers = normalize(blockedUsers, MAX_RULES, MAX_WORD_LENGTH).stream()
                .map(StreamChatRules::userKey).filter(s -> !s.isEmpty()).distinct().toList();
        this.blockedWords = normalize(blockedWords, MAX_RULES, MAX_WORD_LENGTH);
        this.blockedWordPatterns = this.blockedWords.stream().map(StreamChatRules::compileWord).toList();
    }

    public static StreamChatRules empty() {
        return new StreamChatRules(List.of(), List.of());
    }

    private static List<String> normalize(Collection<String> values, int maxRules, int maxLength) {
        if (values == null) return List.of();
        List<String> result = new ArrayList<>();
        for (String value : values) {
            if (value == null) continue;
            String normalized = value.trim().toLowerCase(Locale.ROOT);
            if (normalized.isEmpty() || normalized.length() > maxLength || result.contains(normalized)) continue;
            result.add(normalized);
            if (result.size() == maxRules) break;
        }
        return List.copyOf(result);
    }

    private static String userKey(String value) {
        String key = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        while (key.startsWith("@")) key = key.substring(1).trim();
        return key;
    }

    private static Pattern compileWord(String word) {
        String left = Character.isLetterOrDigit(word.charAt(0)) ? "\\b" : "";
        String right = Character.isLetterOrDigit(word.charAt(word.length() - 1)) ? "\\b" : "";
        return Pattern.compile(left + Pattern.quote(word) + right,
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    /** Reject blocked chat only; alerts and connection status remain intact. */
    public boolean accepts(StreamEventBus.Event event) {
        if (event.kind() != StreamEventBus.Kind.CHAT) return true;
        if (blockedUsers.contains(userKey(event.user()))
                || blockedUsers.contains(userKey(event.displayName()))) return false;
        String message = event.message();
        for (Pattern pattern : blockedWordPatterns) {
            if (pattern.matcher(message).find()) return false;
        }
        return true;
    }

    public List<String> blockedUsers() { return blockedUsers; }
    public List<String> blockedWords() { return blockedWords; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof StreamChatRules that)) return false;
        return blockedUsers.equals(that.blockedUsers) && blockedWords.equals(that.blockedWords);
    }

    @Override
    public int hashCode() { return Objects.hash(blockedUsers, blockedWords); }

    @Override
    public String toString() {
        return "StreamChatRules[blockedUsers=" + blockedUsers + ", blockedWords=" + blockedWords + "]";
    }
}
