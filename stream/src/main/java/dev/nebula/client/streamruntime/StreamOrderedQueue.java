package dev.nebula.client.streamruntime;

import java.util.AbstractList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

/** Ordered queue with snapshot iteration for UI and playback readers. */
public final class StreamOrderedQueue<T> extends AbstractList<T> {
    private final CopyOnWriteArrayList<T> entries = new CopyOnWriteArrayList<>();
    @Override public T get(int index) { return entries.get(index); }
    @Override public int size() { return entries.size(); }
    @Override public void add(int index, T value) { entries.add(index, java.util.Objects.requireNonNull(value)); }
    @Override public T remove(int index) { return entries.remove(index); }
    @Override public boolean remove(Object value) { return entries.remove(value); }
    @Override public boolean removeAll(java.util.Collection<?> values) { return entries.removeAll(values); }
    @Override public boolean removeIf(Predicate<? super T> predicate) { return entries.removeIf(predicate); }
    @Override public void clear() { entries.clear(); }
    @Override public Iterator<T> iterator() { return entries.iterator(); }
    /** Remove a matching entry, preserving order of all other entries. */
    public synchronized T takeFirstMatching(Predicate<? super T> predicate) {
        for (int i = 0; i < entries.size(); i++) {
            T entry = entries.get(i);
            if (predicate.test(entry)) return entries.remove(i);
        }
        return null;
    }

    /** Move an existing entry to the front without duplicating it. */
    public synchronized boolean moveFirstMatchingToFront(Predicate<? super T> predicate) {
        for (int i = 0; i < entries.size(); i++) {
            T entry = entries.get(i);
            if (predicate.test(entry)) {
                if (i > 0) {
                    entries.remove(i);
                    entries.add(0, entry);
                }
                return true;
            }
        }
        return false;
    }

    /** Poll the head, or return null when empty. */
    public synchronized T poll() { return entries.isEmpty() ? null : entries.remove(0); }

    /** Insert a replay at the head, preserving the remaining order. */
    public synchronized void prepend(T entry) { entries.add(0, java.util.Objects.requireNonNull(entry)); }

    public List<T> snapshot() { return List.copyOf(entries); }
}
