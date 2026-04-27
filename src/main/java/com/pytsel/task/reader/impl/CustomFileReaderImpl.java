package com.pytsel.task.reader.impl;

import com.pytsel.task.exception.CustomException;
import com.pytsel.task.reader.CustomFileReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class CustomFileReaderImpl implements CustomFileReader {

    private static final Logger logger = LogManager.getLogger(CustomFileReaderImpl.class);
    private static final String FILE_PATH = "data/data.txt";

    @Override
    public List<String> readFile() throws CustomException {
        Path path = Paths.get(FILE_PATH);
        if (!Files.exists(path)) {
            logger.error("Data file not found at path: {}", FILE_PATH);
            throw new CustomException("There is no data file at: " + FILE_PATH);
        }
        try {
            List<String> result = Files.readAllLines(path);
            logger.info("File read successfully. Lines: {}", result.size());
            return result;
        } catch (IOException e) {
            logger.error("Failed to read file: {}", FILE_PATH, e);
            throw new CustomException("Failed to read file: " + FILE_PATH, e);
        }
    }
}