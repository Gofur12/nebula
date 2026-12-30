package dev.nebula.client.streamruntime;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Immutable filter rules for the Nebula stream pipeline. */
public record StreamChatRules(List<String> blockedUsers, List<String> blockedWords) {
    public StreamChatRules {
        blockedUsers = normalize(blockedUsers);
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

    /** Reject blocked chat only; alerts and connection status remain intact. */
    public boolean accepts(StreamEventBus.Event event) {
        if (event.kind() != StreamEventBus.Kind.CHAT) return true;
        String user = event.user().trim().toLowerCase(Locale.ROOT);
        String message = event.message().toLowerCase(Locale.ROOT);
        return !blockedUsers.contains(user) && blockedWords.stream().noneMatch(message::contains);
    }
}
