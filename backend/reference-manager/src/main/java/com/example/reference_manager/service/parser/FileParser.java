package com.example.reference_manager.service.parser;

import java.io.InputStream;
import java.util.List;

public interface FileParser {
    <T> List<T> parse(InputStream inputStream, Class<T> type);
}
