package com.dnyan.t24.config;

import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Thread-safe configuration manager.
 * Loads properties from config.properties once and merges environment variables (with higher priority).
 */
@Slf4j
@Singleton
public final class ConfigManager {

    private final String configFile = "config.properties";
    private final Properties props = new Properties();
    private final ConcurrentMap<String, String> cache = new ConcurrentHashMap<>();

    public ConfigManager() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(configFile)) {
            if (input != null) {
                props.load(input);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public String get(String key) {
        return cache.computeIfAbsent(key, k -> {
            String envValue = System.getenv(k);
            return envValue != null ? envValue : props.getProperty(k);
        });
    }
}


