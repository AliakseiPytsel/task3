package com.pytsel.task.state;

import com.pytsel.task.entity.User;

public interface UserState {
    boolean doAction(User user);
}