package dev.nebula.client.streamruntime;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Platform-scoped role hints for stream requests. */
public final class StreamKnownUsers {
    private final Set<String> followers = new HashSet<>(), gifters = new HashSet<>();
    private final HashMap<String, Long> amounts = new HashMap<>();

    private static String key(String platform, String name) {
        return name == null || name.isBlank() ? "" :
                (platform == null ? "YT" : platform) + ":" + name.trim().toLowerCase(Locale.ROOT);
    }
    private static void add(Set<String> set, String key) {
        if (key.isEmpty()) return;
        if (set.size() >= 2048) set.clear();
        set.add(key);
    }
    private void amount(String key, long value) {
        if (key.isEmpty() || value <= 0) return;
        if (amounts.size() >= 2048) amounts.clear();
        amounts.merge(key, value, Math::max);
    }
    public synchronized void follower(String platform, String user, String display) {
        add(followers, key(platform, user)); add(followers, key(platform, display));
    }
    public synchronized void gifter(String platform, String user, String display, long value) {
        add(gifters, key(platform, user)); add(gifters, key(platform, display));
        amount(key(platform, user), value); amount(key(platform, display), value);
    }
    public synchronized boolean isFollower(String platform, String user, String display) {
        return followers.contains(key(platform, user)) || followers.contains(key(platform, display));
    }
    public synchronized boolean isGifter(String platform, String user, String display) {
        return gifters.contains(key(platform, user)) || gifters.contains(key(platform, display));
    }
    public synchronized long maxGift(String platform, String user, String display) {
        return Math.max(amounts.getOrDefault(key(platform, user), 0L),
                amounts.getOrDefault(key(platform, display), 0L));
    }
    public synchronized void clear() { followers.clear(); gifters.clear(); amounts.clear(); }
}
