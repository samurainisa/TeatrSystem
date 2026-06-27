package ru.teatr.core;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ru.teatr.api.ApiError;

@RestController
public class ApiErrorController implements ErrorController {
    @RequestMapping("/error")
    public ResponseEntity<ApiError> handleError(HttpServletRequest request) {
        Object statusAttr = request.getAttribute("jakarta.servlet.error.status_code");
        int statusCode = statusAttr instanceof Integer ? (Integer) statusAttr : 500;
        HttpStatus status = HttpStatus.resolve(statusCode);
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        if (status == HttpStatus.NOT_FOUND) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("API-метод не найден.", "Откройте /api/docs/ для списка доступных методов."));
        }

        if (status == HttpStatus.METHOD_NOT_ALLOWED) {
            return ResponseEntity.status(status).body(new ApiError("Недопустимый метод запроса."));
        }

        if (status == HttpStatus.UNAUTHORIZED) {
            return ResponseEntity.status(status).body(new ApiError("Требуется авторизация."));
        }

        if (status == HttpStatus.FORBIDDEN) {
            return ResponseEntity.status(status).body(new ApiError("Доступ запрещён."));
        }

        return ResponseEntity.status(status).body(new ApiError("Ошибка обработки запроса."));
    }
}

