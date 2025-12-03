🧵 ConcurrentHashMap-Lite (Striped Lock Implementation)

A lightweight, educational Java implementation of a concurrency-safe hash map, inspired by the design of Java’s ConcurrentHashMap (JDK 1.5–1.7 era).

This project focuses on:

Striped locking (multiple locks instead of one global lock)

Thread-safe writes using ReentrantLock

Lock-free reads (eventual consistency)

Bucketed hashing inside segments

Concurrent correctness testing using multi-threaded JUnit tests

🚀 Features
✔ Lock Striping

Keys are assigned to one of N stripes using their hash, so only one segment is locked per put/remove.
This improves concurrency compared to using a single global lock.

✔ Lock-Free Reads

get() does not acquire any lock, providing high read throughput — similar to real ConcurrentHashMap.

✔ Separate Segments

Each segment maintains:

Its own bucket array

Its own lock

Its own size counter

✔ Clean Hash Spreading

We use the same bit-mixing trick as real CHM:

h ^= (h >>> 16);


This reduces collisions by mixing high and low bits.

🧩 Architecture Overview
ConcurrentMapLite<K, V>          (Public API / Facade)
        |
        +--> MapEngine<K, V>     (Strategy Interface)
                |
                +--> StripedLockMapEngine<K, V>
                        |
                        +--> Segment[] stripes
                                |
                                +--> Node<K, V>[] buckets


Facade Pattern: Simplifies public API

Strategy Pattern: Multiple concurrency engines can be plugged in

Segmented Design: Each stripe handles its own locking + storage

🛠 How Operations Work
🔹 get(key)

Compute spread hash

Find correct segment (stripe)

Find bucket inside segment

Traverse linked list

No lock acquired

🔹 put(key, value)

Lock the responsible segment

Scan bucket; update if key exists

Else insert a new node at head

Unlock segment

🔹 remove(key)

Lock segment

Remove node from bucket chain

Update per-segment size

Unlock

🧪 Concurrency Testing

This project includes multi-threaded unit tests using:

CountDownLatch to start all threads at once

20 threads doing concurrent puts

10 threads doing concurrent removes

Stress testing correctness and thread safety

Example snippet:

startLatch.countDown(); // release all threads at once
doneLatch.await();      // wait for all workers to finish
assertEquals(expectedSize, map.size());


These tests ensure:

No lost updates

No corruption

Consistent size tracking

📦 Usage Example
ConcurrentMapLite<String, Integer> map =
    new ConcurrentMapLite<>(1000, 8, ConcurrencyStrategy.STRIPED_LOCK);

map.put("a", 1);
map.put("b", 2);

System.out.println(map.get("a")); // prints 1
map.remove("a");

🧭 Future Enhancements

Support for dynamic resizing

CAS-based (mostly lock-free) engine

Per-segment expansion

Red-black tree bins (JDK8-style)

Metrics (hit/miss, collisions per bucket)

🎯 Purpose

This implementation is intentionally simplified to help you understand:

How concurrent maps work under the hood

Why lock striping improves concurrency

How real Java ConcurrentHashMap evolved

How to implement concurrency primitives cleanly

Perfect for:

Interview preparation

Systems + concurrency practice

Low-level design exploration

Deepening intuition about real CHM internals
