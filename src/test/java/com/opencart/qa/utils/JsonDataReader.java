package com.opencart.qa.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

public final class JsonDataReader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonDataReader() {
    }

    public static Object[][] readTestData(String classpathResource) {
        try (InputStream is = JsonDataReader.class.getClassLoader().getResourceAsStream(classpathResource)) {
            if (is == null) {
                throw new IllegalArgumentException("Test data resource not found: " + classpathResource);
            }
            List<Map<String, Object>> records = MAPPER.readValue(is, new TypeReference<>() {
            });
            Object[][] result = new Object[records.size()][1];
            for (int i = 0; i < records.size(); i++) {
                result[i][0] = records.get(i);
            }
            return result;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read JSON test data: " + classpathResource, e);
        }
    }
}
