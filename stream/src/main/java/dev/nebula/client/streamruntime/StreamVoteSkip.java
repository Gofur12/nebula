package dev.nebula.client.streamruntime;

import java.util.HashSet;
import java.util.Set;

/** Tracks unique skip votes for the current track. */
public final class StreamVoteSkip {
    private final Set<String> voters = new HashSet<>();
    private String trackKey = "";

    public synchronized int vote(String key, String user) {
        if (key == null || key.isEmpty() || user == null || user.isEmpty()) return voters.size();
        if (!key.equals(trackKey)) reset(key);
        voters.add(user);
        return voters.size();
    }

    public synchronized void reset(String key) {
        trackKey = key == null ? "" : key;
        voters.clear();
    }

    public synchronized int count() {
        return voters.size();
    }
}
