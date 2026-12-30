package dev.nebula.client.streamruntime;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/** Client-owned pending approval storage. Mutations are atomic; snapshots are immutable. */
public final class StreamPendingApprovals<T> {
    private final ArrayList<T> entries = new ArrayList<>();
    private final Function<T, String> id;

    public StreamPendingApprovals(Function<T, String> id) {
        this.id = java.util.Objects.requireNonNull(id);
    }

    public synchronized void insert(int index, T entry) {
        if (entry != null) entries.add(index, entry);
    }

    public synchronized T take(String requestId) {
        return StreamApprovalQueue.take(entries, requestId, id);
    }

    public synchronized T removeAt(int index) { return entries.remove(index); }
    public synchronized int size() { return entries.size(); }
    public synchronized boolean isEmpty() { return entries.isEmpty(); }
    public synchronized T get(int index) { return entries.get(index); }
    public synchronized List<T> snapshot() { return List.copyOf(entries); }
    public synchronized boolean removeAll(List<T> removed) { return entries.removeAll(removed); }
    public synchronized void clear() { entries.clear(); }
    public synchronized int removeIf(Predicate<T> predicate) {
        int before = entries.size();
        entries.removeIf(predicate);
        return before - entries.size();
    }
}
