package com.sdet.ui.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static final Properties properties = new Properties();

    static {
        // Ładowanie pliku config.properties ze ścieżki resources
        try (InputStream inputStream = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (inputStream == null) {
                throw new RuntimeException("Nie znaleziono pliku config.properties w folderze resources!");
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Nie można załadować pliku config.properties z classpath", e);
        }
    }

    public static String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null) throw new RuntimeException("Brak klucza '" + key + "' w config.properties");
        return value;
    }
}
