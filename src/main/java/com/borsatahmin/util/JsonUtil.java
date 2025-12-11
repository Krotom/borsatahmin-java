package com.borsatahmin.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Error-tolerant JSON I/O utility
 */
@Slf4j
public class JsonUtil {

    private static final ObjectMapper objectMapper;

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.configure(SerializationFeature.INDENT_OUTPUT, true);
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
    }

    /**
     * Convert object to JSON string
     */
    public static <T> String toJson(T object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            log.error("Error converting object to JSON", e);
            return "{}";
        }
    }

    /**
     * Convert object to pretty JSON string
     */
    public static <T> String toPrettyJson(T object) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
        } catch (JsonProcessingException e) {
            log.error("Error converting object to pretty JSON", e);
            return "{}";
        }
    }

    /**
     * Parse JSON string to object
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("Error parsing JSON to object: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Write object to JSON file
     */
    public static <T> boolean writeToFile(T object, Path filePath) {
        try {
            // Create parent directories if they don't exist
            Files.createDirectories(filePath.getParent());
            objectMapper.writeValue(filePath.toFile(), object);
            log.debug("Successfully wrote JSON to file: {}", filePath);
            return true;
        } catch (IOException e) {
            log.error("Error writing JSON to file: {}", filePath, e);
            return false;
        }
    }

    /**
     * Write object to JSON file (File version)
     */
    public static <T> boolean writeToFile(T object, File file) {
        return writeToFile(object, file.toPath());
    }

    /**
     * Read object from JSON file
     */
    public static <T> T readFromFile(Path filePath, Class<T> clazz) {
        try {
            if (!Files.exists(filePath)) {
                log.warn("File does not exist: {}", filePath);
                return null;
            }
            T result = objectMapper.readValue(filePath.toFile(), clazz);
            log.debug("Successfully read JSON from file: {}", filePath);
            return result;
        } catch (IOException e) {
            log.error("Error reading JSON from file: {}", filePath, e);
            return null;
        }
    }

    /**
     * Read object from JSON file (File version)
     */
    public static <T> T readFromFile(File file, Class<T> clazz) {
        return readFromFile(file.toPath(), clazz);
    }

    /**
     * Check if a file contains valid JSON
     */
    public static boolean isValidJson(Path filePath) {
        try {
            if (!Files.exists(filePath)) {
                return false;
            }
            objectMapper.readTree(filePath.toFile());
            return true;
        } catch (IOException e) {
            log.debug("Invalid JSON in file: {}", filePath);
            return false;
        }
    }

    /**
     * Get the ObjectMapper instance for advanced usage
     */
    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }
}
