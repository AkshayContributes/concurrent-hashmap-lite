package org.example.service;

import org.example.enums.ConcurrencyStrategy;

public class ConcurrentHashMapLite<K, V> implements ConcurrentMapLite<K, V> {
    private final MapEngine<K, V> engine;

    public ConcurrentHashMapLite(int capacity, int stripes, ConcurrencyStrategy strategy) {
        if(capacity <= 0 || stripes <= 0) {
            throw new IllegalArgumentException("Capacity and stripes must be greater than 0");
        }

        switch (strategy) {
            case STRIPED_LOCK -> engine = new StripedLockMapEngine<>(capacity, stripes);
            default -> throw new IllegalArgumentException("Strategy invalid");
        }
    }

    @Override
    public V get(K key) {
        return engine.get(key);
    }

    @Override
    public void put(K key, V value) {
        engine.put(key, value);
    }

    @Override
    public V remove(K key) {
        return engine.remove(key);
    }

    @Override
    public boolean containsKey(K key) {
        return engine.containsKey(key);
    }

    @Override
    public int size() {
        return engine.size();
    }
}
