package com.alyx.contactmerger.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.alyx.contactmerger.contacts.ContactDataMapper.MethodCall;

import org.junit.Test;

public class ShiftedExpireLRUTest {

    @Test
    public void returnsValueForEqualKeyBeforeExpiry() {
        ShiftedExpireLRU cache = new ShiftedExpireLRU(60_000, 10);
        cache.put(new MethodCall("getContactById", 42L, true), "value");

        assertEquals("value", cache.get(new MethodCall("getContactById", 42L, true)));
        assertNull(cache.get(new MethodCall("getContactById", 43L, true)));
    }

    @Test
    public void expiredEntriesAreNotReturned() throws InterruptedException {
        ShiftedExpireLRU cache = new ShiftedExpireLRU(1, 10);
        MethodCall key = new MethodCall("getContactIDs");
        cache.put(key, "value");
        Thread.sleep(20);

        assertNull(cache.get(key));
        assertEquals(0, cache.size());
    }

    @Test
    public void respectsCapacity() {
        ShiftedExpireLRU cache = new ShiftedExpireLRU(60_000, 2);
        cache.put(new MethodCall("m", 1), 1);
        cache.put(new MethodCall("m", 2), 2);
        cache.put(new MethodCall("m", 3), 3);

        assertEquals(2, cache.size());
        assertNull(cache.get(new MethodCall("m", 1)));
    }

    @Test
    public void nonMethodCallKeysReturnNull() {
        ShiftedExpireLRU cache = new ShiftedExpireLRU(60_000, 2);
        assertNull(cache.get("not a method call"));
    }
}
