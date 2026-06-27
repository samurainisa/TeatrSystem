package ru.teatr.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public class Paging {
    private Paging() {}

    public static <T> DrfPage<T> toDrf(Page<T> page, int currentPage, Map<String, String> queryParams) {
        String next = page.hasNext() ? buildUrl(currentPage + 1, queryParams) : null;
        String previous = page.hasPrevious() ? buildUrl(Math.max(currentPage - 1, 1), queryParams) : null;
        return new DrfPage<>(page.getTotalElements(), next, previous, page.getContent());
    }

    public static Map<String, String> params(String search, String ordering) {
        Map<String, String> params = new LinkedHashMap<>();
        if (search != null && !search.isBlank()) {
            params.put("search", search);
        }
        if (ordering != null && !ordering.isBlank()) {
            params.put("ordering", ordering);
        }
        return params;
    }

    private static String buildUrl(int page, Map<String, String> queryParams) {
        var builder = ServletUriComponentsBuilder.fromCurrentRequestUri();
        Map<String, String> params = new LinkedHashMap<>(queryParams);
        params.put("page", String.valueOf(page));
        for (var e : params.entrySet()) {
            builder.replaceQueryParam(e.getKey(), e.getValue());
        }
        return builder.build().toUriString();
    }
}
