package com.alyx.contactmerger.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LRUTest {

    @Test
    public void evictsLeastRecentlyUsedEntryWhenCapacityIsExceeded() {
        LRU<String, Integer> lru = new LRU<>(2);
        lru.put("a", 1);
        lru.put("b", 2);
        lru.get("a"); // "b" devient l'entrée la moins récemment utilisée
        lru.put("c", 3);

        assertEquals(2, lru.size());
        assertTrue(lru.containsKey("a"));
        assertFalse(lru.containsKey("b"));
        assertTrue(lru.containsKey("c"));
    }
}
