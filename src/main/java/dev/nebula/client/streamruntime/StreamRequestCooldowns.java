package dev.nebula.client.streamruntime;

import java.util.LinkedHashMap;

/** Bounded request cooldown state, shared with the transitional request adapter. */
public final class StreamRequestCooldowns {
    private final LinkedHashMap<String, Long> users = new LinkedHashMap<>();
    private long globalUntil;
    public synchronized long globalUntil() { return globalUntil; }
    public synchronized Long userUntil(String user) { return users.get(user); }
    public synchronized void setGlobal(long until) { globalUntil = until; }
    public synchronized void putUser(String user, long until, long now) {
        if (users.size() >= 512) {
            users.entrySet().removeIf(e -> e.getValue() <= now);
            if (users.size() >= 512) users.clear();
        }
        users.put(user, until);
    }
    public synchronized void removeUser(String user) { users.remove(user); }
    public synchronized void clear() { users.clear(); globalUntil = 0; }
}
