package ru.teatr.core;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ru.teatr.config.AppProperties;

@RestController
@RequestMapping("/api/about")
public class AboutController {
    private final AppProperties properties;

    public AboutController(AppProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/")
    public AuthorDto about() {
        return new AuthorDto(properties.getAuthor());
    }
}

