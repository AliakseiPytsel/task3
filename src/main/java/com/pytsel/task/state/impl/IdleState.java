package com.pytsel.task.state.impl;

import com.pytsel.task.entity.User;
import com.pytsel.task.state.UserState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;

public class IdleState implements UserState {

    private static final Logger logger = LogManager.getLogger(IdleState.class);
    private static final long IDLE_DURATION_MS = 200;

    @Override
    public boolean doAction(User user) {
        try {
            logger.info("User-{} is idle, waiting before next attempt...", user.getUserId());
            TimeUnit.MILLISECONDS.sleep(IDLE_DURATION_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("User-{} idle interrupted", user.getUserId());
        }
        return false;
    }
}