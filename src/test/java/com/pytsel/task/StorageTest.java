package com.pytsel.task;

import com.pytsel.task.entity.Storage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StorageTest {

    private Storage storage;

    @BeforeEach
    void setUp() {
        storage = Storage.getInstance();
    }

    @Test
    void testSingletonReturnsSameInstance() {
        Storage another = Storage.getInstance();
        assertSame(storage, another);
    }

    @Test
    void testAddIncreasesUsedCapacity() {
        int before = storage.getUsedCapacity();
        if (before < storage.getMaxCapacity()) {
            assertTrue(storage.add());
            assertEquals(before + 1, storage.getUsedCapacity());
            storage.remove();
        }
    }

    @Test
    void testRemoveDecreasesUsedCapacity() {
        storage.add();
        int before = storage.getUsedCapacity();
        assertTrue(storage.remove());
        assertEquals(before - 1, storage.getUsedCapacity());
    }

    @Test
    void testRemoveOnEmptyStorageReturnsFalse() {
        while (storage.getUsedCapacity() > 0) {
            storage.remove();
        }
        assertFalse(storage.remove());
    }

    @Test
    void testAddOnFullStorageReturnsFalse() {
        while (storage.getUsedCapacity() < storage.getMaxCapacity()) {
            storage.add();
        }
        assertFalse(storage.add());
        while (storage.getUsedCapacity() > 0) {
            storage.remove();
        }
    }
}