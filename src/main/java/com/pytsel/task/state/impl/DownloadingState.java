package com.pytsel.task.state.impl;

import com.pytsel.task.entity.User;
import com.pytsel.task.state.UserState;

public class DownloadingState implements UserState {

    @Override
    public boolean doAction(User user) {
        return user.getServer().download();
    }
}