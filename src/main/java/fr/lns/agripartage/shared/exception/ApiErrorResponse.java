package fr.lns.agripartage.shared.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> details
) {
    public ApiErrorResponse(int status, String error, String message) {
        this(LocalDateTime.now(), status, error, message, Map.of());
    }

    public ApiErrorResponse(int status, String error, String message, Map<String, String> details) {
        this(LocalDateTime.now(), status, error, message, details);
    }
}
