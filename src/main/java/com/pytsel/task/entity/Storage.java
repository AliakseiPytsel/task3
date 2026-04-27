package com.pytsel.task.entity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.locks.ReentrantLock;

public class Storage {

    private static final Logger logger = LogManager.getLogger(Storage.class);
    private static final ReentrantLock instanceLock = new ReentrantLock();
    private static Storage instance;

    private final ReentrantLock capacityLock = new ReentrantLock();
    private final int maxCapacity;
    private int usedCapacity;

    private Storage() {
        this.maxCapacity = 10;
        this.usedCapacity = 0;
        logger.info("Storage initialized with capacity: {}", maxCapacity);
    }

    public static Storage getInstance() {
        if (instance == null) {
            instanceLock.lock();
            try {
                if (instance == null) {
                    instance = new Storage();
                }
            } finally {
                instanceLock.unlock();
            }
        }
        return instance;
    }

    public boolean add() {
        capacityLock.lock();
        try {
            if (usedCapacity < maxCapacity) {
                usedCapacity++;
                logger.info("File uploaded. Used: {}/{}", usedCapacity, maxCapacity);
                return true;
            } else {
                logger.warn("Storage is full: upload rejected");
                return false;
            }
        } finally {
            capacityLock.unlock();
        }
    }

    public boolean remove() {
        capacityLock.lock();
        try {
            if (usedCapacity > 0) {
                usedCapacity--;
                logger.info("File downloaded. Used: {}/{}", usedCapacity, maxCapacity);
                return true;
            } else {
                logger.warn("Storage is empty: download rejected");
                return false;
            }
        } finally {
            capacityLock.unlock();
        }
    }

    public int getUsedCapacity() {
        capacityLock.lock();
        try {
            return usedCapacity;
        } finally {
            capacityLock.unlock();
        }
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }
}