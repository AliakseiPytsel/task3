package com.pytsel.task.entity;

import com.pytsel.task.state.UserState;
import com.pytsel.task.state.impl.IdleState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;

public class User implements Callable<String> {

    private static final Logger logger = LogManager.getLogger(User.class);
    private static final int MAX_ATTEMPTS = 5;

    private final Server server;
    private final AtomicReference<UserState> state;
    private final UserState intendedState;
    private final int userId;

    public User(Server server, UserState initialState, int userId) {
        this.server = server;
        this.state = new AtomicReference<>(initialState);
        this.intendedState = initialState;
        this.userId = userId;
    }

    public void goIdle() {
        state.set(new IdleState());
    }

    public void restoreIntendedState() {
        state.set(intendedState);
    }

    public Server getServer() {
        return server;
    }

    public UserState getState() {
        return state.get();
    }

    public int getUserId() {
        return userId;
    }

    @Override
    public String call() {
        logger.info("User-{} [{}] started", userId, Thread.currentThread().getName());

        int attempts = 0;
        boolean success = false;

        while (attempts < MAX_ATTEMPTS && !success) {
            success = state.get().doAction(this);

            if (!success) {
                attempts++;
                logger.warn("User-{} attempt {}/{} failed", userId, attempts, MAX_ATTEMPTS);
                if (attempts < MAX_ATTEMPTS) {
                    goIdle();
                    state.get().doAction(this);
                    restoreIntendedState();
                }
            }
        }

        String result = success
                ? String.format("User-%d completed successfully", userId)
                : String.format("User-%d failed after %d attempts", userId, MAX_ATTEMPTS);

        logger.info("User-{} [{}] finished: {}", userId, Thread.currentThread().getName(), result);
        return result;
    }
}