package com.pytsel.task.factory;

import com.pytsel.task.entity.Server;
import com.pytsel.task.entity.User;
import com.pytsel.task.exception.CustomException;
import com.pytsel.task.state.UserState;
import com.pytsel.task.state.impl.DownloadingState;
import com.pytsel.task.state.impl.UploadingState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class UserFactory {

    private static final Logger logger = LogManager.getLogger(UserFactory.class);

    private UserFactory() {
    }

    public static List<User> createUsers(List<String> lines, Server server) throws CustomException {
        List<User> users = new ArrayList<>();
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split(",");
            if (parts.length != 2) {
                throw new CustomException("Invalid data format (expected 'id,ACTION'): " + trimmed);
            }
            int userId;
            try {
                userId = Integer.parseInt(parts[0].trim());
            } catch (NumberFormatException e) {
                throw new CustomException("Invalid user id: " + parts[0].trim(), e);
            }
            String action = parts[1].trim().toUpperCase();
            UserState state = switch (action) {
                case "UPLOAD"   -> new UploadingState();
                case "DOWNLOAD" -> new DownloadingState();
                default         -> throw new CustomException("Unknown action: " + action);
            };
            users.add(new User(server, state, userId));
            logger.info("User-{} created with action: {}", userId, action);
        }
        return users;
    }
}