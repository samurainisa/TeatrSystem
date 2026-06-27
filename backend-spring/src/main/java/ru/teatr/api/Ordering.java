package ru.teatr.api;

import java.util.Map;

import org.springframework.data.domain.Sort;

public class Ordering {
    private Ordering() {}

    public static Sort parse(String ordering, Map<String, String> allowed) {
        if (ordering == null || ordering.isBlank()) {
            return Sort.unsorted();
        }

        String raw = ordering.trim();
        Sort.Direction dir = Sort.Direction.ASC;
        if (raw.startsWith("-")) {
            dir = Sort.Direction.DESC;
            raw = raw.substring(1);
        }

        String property = allowed.get(raw);
        if (property == null) {
            return Sort.unsorted();
        }

        return Sort.by(dir, property);
    }
}

