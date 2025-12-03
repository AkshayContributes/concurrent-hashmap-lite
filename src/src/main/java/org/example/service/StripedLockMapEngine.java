package org.example.service;


import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

public class StripedLockMapEngine<K, V> implements MapEngine<K, V>{

    private final int capacity;
    private final int stripeCount;
    private final Segment<K, V>[] segments;

    private static final Logger logger = Logger.getLogger("com.example.service.StripedLockMapEngine");

    @SuppressWarnings("unchecked")
    public StripedLockMapEngine(int capacity, int stripeCount) {
        this.capacity = capacity;
        this.stripeCount = stripeCount;
        this.segments = new Segment[stripeCount];

        int initialTableSize = 16;
        for (int i =0; i<stripeCount; i++) {
            this.segments[i] = new Segment<>(initialTableSize);
        }
    }

    @Override
    public V get(K key) {
        if (key == null) {
            throw new NullPointerException("Invalid Key");
        }

        int hash = spread(key.hashCode());
        Segment<K, V> seg = segmentFor(hash);
        Node<K, V>[] table = seg.table;

        int idx = bucketIndex(hash, table.length);
        Node<K, V> node = table[idx];

        while(node != null) {
            if(node.hash == hash && key.equals(node.key)) {
                return node.value;
            }
            node = node.next;
        }

        return null;
    }

    @Override
    public void put(K key, V value) {

        if(key == null) {
            throw new NullPointerException("Invalid Key");
        }
        int hash = spread(key.hashCode());
        Segment<K, V> seg = segmentFor(hash);
        seg.lock.lock();
        try {
            Node<K, V>[] table = seg.table;
            int idx = bucketIndex(hash, table.length);
            Node<K, V> head = table[idx];

            Node<K, V> node = head;
            while(node != null) {
                logger.info("Key already exists, overwriting value");
                if(node.hash == hash && key.equals(node.key)){
                    node.value = value;
                    return;
                }
                node = node.next;
            }

            logger.info("Key doesn't exist, putting in map");
            Node<K, V> newNode = new Node<K, V>(key, value, hash, head);
            table[idx] = newNode;
            seg.size++;

        }finally {
            seg.lock.unlock();
        }
    }

    @Override
    public V remove(K key) {
        if(key == null) {
            throw new NullPointerException("Invalid key");
        }

        int hash = spread(key.hashCode());
        Segment<K, V> seg = segmentFor(hash);
        seg.lock.lock();
        try {
            Node<K, V>[] table = seg.table;
            int idx = bucketIndex(hash, table.length);
            Node<K, V> head = table[idx];

            Node<K, V> node = head;
            Node<K, V> prev = null;
            while(node != null) {
                if (node.hash == hash && key.equals(node.key)) {
                    if(prev == null) {
                        table[idx] = node.next;
                    }else {
                        prev.next = node.next;
                    }

                    seg.size--;
                    node.next = null;
                    return node.value;
                }

                prev = node;
                node = node.next;
            }

            return null;
        }finally {
            seg.lock.unlock();
        }
    }

    @Override
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    @Override
    public int size() {
        int total = 0;
        for(Segment<K, V> seg : segments) {
            seg.lock.lock();
            try{
                total += seg.size;
            }finally {
                seg.lock.unlock();
            }
        }

        return total;
    }

    private Segment<K, V> segmentFor(int hash) {
        int idx = (hash & 0x7fffffff) % stripeCount;
        return segments[idx];
    }

    private int bucketIndex(int hash, int length) {
        return (hash & 0x7fffffff) % length;
    }


    private int spread(int h) {
        h^= (h >>> 16);
        return h;
    }



    @SuppressWarnings("unchecked")
    private static final class Segment<K, V> {
        final ReentrantLock lock = new ReentrantLock();
        Node<K, V>[] table;
        int size;

        Segment(int initialCapacity) {
            this.table = (Node<K, V> []) new Node[initialCapacity];
        }
    }

    private static final class Node<K, V> {
        final K key;
        volatile V value;
        final int hash;
        volatile Node<K, V> next;

        Node(K key, V value, int hash, Node<K, V> next) {
            this.key =   key;
            this.value = value;
            this.hash = hash;
            this.next = next;
        }
    }
}
