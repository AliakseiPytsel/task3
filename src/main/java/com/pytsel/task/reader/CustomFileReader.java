package com.pytsel.task.reader;

import com.pytsel.task.exception.CustomException;

import java.util.List;

public interface CustomFileReader {
    List<String> readFile() throws CustomException;
}