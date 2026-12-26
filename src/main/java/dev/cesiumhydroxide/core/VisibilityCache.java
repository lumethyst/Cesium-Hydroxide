package dev.cesiumhydroxide.core;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

/** Remembers results for about 0.1 s so rays are not traced every frame. Render thread only. */
public final class VisibilityCache<K> {
    private record Entry(boolean visible, long expires) {}

    private final Map<K, Entry> entries = new WeakHashMap<>();

    public boolean get(K key, long now, BooleanSupplier compute) {
        Entry e = entries.get(key);
        if (e != null && now - e.expires() < 0) return e.visible();
        boolean visible = compute.getAsBoolean();
        // spread expiry so everything is not recomputed in the same frame
        long life = 80_000_000L + (System.identityHashCode(key) & 63) * 1_000_000L;
        entries.put(key, new Entry(visible, now + life));
        return visible;
    }
}
