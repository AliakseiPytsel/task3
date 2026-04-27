package com.pytsel.task;

import com.pytsel.task.entity.Server;
import com.pytsel.task.entity.Storage;
import com.pytsel.task.entity.User;
import com.pytsel.task.exception.CustomException;
import com.pytsel.task.factory.UserFactory;
import com.pytsel.task.reader.CustomFileReader;
import com.pytsel.task.reader.impl.CustomFileReaderImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class Main {

    private static final Logger logger = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("=== Application started ===");
        try {
            CustomFileReader fileReader = new CustomFileReaderImpl();
            List<String> lines = fileReader.readFile();

            Storage storage = Storage.getInstance();
            Server server = new Server(storage);

            List<User> users = UserFactory.createUsers(lines, server);
            logger.info("Total users loaded: {}", users.size());

            ExecutorService executor = Executors.newFixedThreadPool(users.size());
            List<Future<String>> futures = new ArrayList<>();

            for (User user : users) {
                futures.add(executor.submit(user));
            }

            for (Future<String> future : futures) {
                try {
                    logger.info("Result: {}", future.get(15, TimeUnit.SECONDS));
                } catch (TimeoutException e) {
                    logger.warn("A task timed out");
                    future.cancel(true);
                } catch (ExecutionException e) {
                    logger.error("Task execution failed: {}", e.getCause().getMessage(), e);
                }
            }

            executor.shutdown();
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                logger.warn("Executor did not terminate in time, forcing shutdown");
                executor.shutdownNow();
            }

        } catch (CustomException e) {
            logger.error("Application error: {}", e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Main thread interrupted", e);
        }

        logger.info("=== Application finished ===");
    }
}