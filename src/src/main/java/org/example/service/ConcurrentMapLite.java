package org.example.service;

public interface ConcurrentMapLite<K, V> {

    public V get(K key);

    public void put(K key, V value);

    public V remove(K key);

    public boolean containsKey(K key);

    public int size();

}
