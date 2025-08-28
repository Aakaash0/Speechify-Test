package com.speechify.LRUCache;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 *
 * Use the provided com.speechify.LRUCacheProviderTest in `src/test/java/LruCacheTest.java` to validate your
 * implementation.
 *
 * You may:
 *  - Read online API references for Java standard library or JVM collections.
 * You must not:
 *  - Read guides about how to code an LRU cache.
 */

public class LRUCacheProvider {
    public static <T> LRUCache<T> createLRUCache(CacheLimits options) {
        return new LRUCache<T>() {
            private final int capacity = options.getMaxItemsCount();
            private final LinkedHashMap<String, T> cache = new LinkedHashMap<String, T>(capacity, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, T> eldest) {
                    return size() > capacity;
                }
            };

            public T get(String key) {
                return cache.get(key);
            }

            public void set(String key, T value) {
                cache.put(key, value);
            }
        };
    }
}
