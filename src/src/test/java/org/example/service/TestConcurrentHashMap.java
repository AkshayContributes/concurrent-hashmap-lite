package org.example.service;

import org.example.enums.ConcurrencyStrategy;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestConcurrentHashMap {
    @Test
    public void testConcurrentPuts_shouldNotLoseEntries() throws InterruptedException {

        int threadCount = 20;
        int keysPerThread  = 1_000;
        int expectedSize = threadCount * keysPerThread;


        ConcurrentMapLite<String, Integer> concurrentMapLite = new ConcurrentHashMapLite<>(expectedSize, 8, ConcurrencyStrategy.STRIPED_LOCK);


        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for(int t = 0; t < threadCount; t++) {
            final int threadId = t;
            Thread worker = new Thread(() -> {
               try {
                   startLatch.await();

                   for (int i= 0; i<keysPerThread; i++) {
                       String key = String.format("t %s - %s", threadId, i);
                       concurrentMapLite.put(key, i);
                   }
               } catch (InterruptedException e) {
                   Thread.currentThread().interrupt();
               } finally {
                   doneLatch.countDown();
               }
            }, "writer-"+t);

            worker.start();
        }

        startLatch.countDown();

        doneLatch.await();

        assertEquals(expectedSize, concurrentMapLite.size(), "Map lost entries under concurrent put");

        for(int t = 0; t < threadCount; t++) {
            String key = String.format("t %s - %s", t, keysPerThread-1);
            Integer val = concurrentMapLite.get(key);
            assertNotNull(val, "Missing value for the given key "+key);
            assertEquals(keysPerThread-1, val);
        }
    }
}
