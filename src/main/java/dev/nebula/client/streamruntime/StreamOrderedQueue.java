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
    public List<T> snapshot() { return List.copyOf(entries); }
}
