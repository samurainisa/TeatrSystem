package ru.teatr.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;

public class DotenvEnvironmentPostProcessor implements EnvironmentPostProcessor {
    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        var dotenv = findDotenvFile();
        if (dotenv == null) {
            return;
        }

        var map = parseDotenv(dotenv);
        if (map.isEmpty()) {
            return;
        }

        MutablePropertySources sources = environment.getPropertySources();
        sources.addFirst(new MapPropertySource("dotenv", map));
    }

    private static Path findDotenvFile() {
        Path current = Path.of(".env");
        if (Files.exists(current)) {
            return current;
        }

        Path backendSpring = Path.of("backend-spring", ".env");
        if (Files.exists(backendSpring)) {
            return backendSpring;
        }

        Path parent = Path.of("..", ".env");
        if (Files.exists(parent)) {
            return parent;
        }

        return null;
    }

    private static Map<String, Object> parseDotenv(Path file) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            for (String rawLine : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                int idx = line.indexOf('=');
                String key = line.substring(0, idx).trim();
                String value = line.substring(idx + 1).trim();
                value = stripQuotes(value);
                if (!key.isEmpty() && !result.containsKey(key)) {
                    result.put(key, value);
                }
            }
        } catch (IOException ignored) {
            return Map.of();
        }
        return result;
    }

    private static String stripQuotes(String value) {
        if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
