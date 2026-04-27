package com.pytsel.task.entity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class Server {

    private static final Logger logger = LogManager.getLogger(Server.class);
    private final ReentrantLock channelLock = new ReentrantLock();
    private final Storage storage;

    public Server(Storage storage) {
        this.storage = storage;
    }

    public boolean upload() {
        channelLock.lock();
        try {
            logger.info("[{}] Channel occupied for UPLOAD", Thread.currentThread().getName());
            TimeUnit.MILLISECONDS.sleep(500);
            return storage.add();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("[{}] Upload interrupted", Thread.currentThread().getName());
            return false;
        } finally {
            channelLock.unlock();
        }
    }

    public boolean download() {
        channelLock.lock();
        try {
            logger.info("[{}] Channel occupied for DOWNLOAD", Thread.currentThread().getName());
            TimeUnit.MILLISECONDS.sleep(500);
            return storage.remove();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("[{}] Download interrupted", Thread.currentThread().getName());
            return false;
        } finally {
            channelLock.unlock();
        }
    }

    public Storage getStorage() {
        return storage;
    }
}