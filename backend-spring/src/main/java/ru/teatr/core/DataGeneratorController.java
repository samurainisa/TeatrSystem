package ru.teatr.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ru.teatr.api.ApiError;
import ru.teatr.core.DataGeneratorService.GenerateResult;

@RestController
@RequestMapping("/api/dev/generate-data")
public class DataGeneratorController {
    private static final Logger log = LoggerFactory.getLogger(DataGeneratorController.class);
    private final DataGeneratorService generator;

    public DataGeneratorController(DataGeneratorService generator) {
        this.generator = generator;
    }

    @PostMapping
    public ResponseEntity<?> generateData(
        @RequestParam(defaultValue = "20") int users,
        @RequestParam(defaultValue = "3") int halls,
        @RequestParam(defaultValue = "10") int plays,
        @RequestParam(defaultValue = "30") int sessions,
        @RequestParam(defaultValue = "50") int bookings,
        @RequestParam(defaultValue = "false") boolean clear
    ) {
        try {
            GenerateResult result = generator.generate(users, halls, plays, sessions, bookings, clear);
            return ResponseEntity.status(HttpStatus.OK).body(result);
        } catch (Exception ex) {
            log.error("Ошибка при генерации данных", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiError("Ошибка при генерации данных: " + ex.getMessage()));
        }
    }
}

