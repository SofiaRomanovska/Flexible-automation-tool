package com.example.automazier_coursach.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Глобальний обробник винятків для REST API
 * Забезпечує централізовану обробку помилок та повернення уніфікованих JSON відповідей
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Обробка помилок валідації (@Valid)
     * Повертає детальну інформацію про поля з помилками
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        Map<String, Object> response = createErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Помилка валідації вхідних даних",
            errors
        );

        log.error("Помилка валідації: {}", errors);
        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Обробка помилок цілісності даних (порушення constraints БД)
     * Наприклад: дублікати унікальних ключів, порушення foreign key
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        Map<String, Object> response = createErrorResponse(
            HttpStatus.CONFLICT.value(),
            "Помилка цілісності даних",
            ex.getMostSpecificCause().getMessage()
        );

        log.error("Помилка цілісності даних: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    /**
     * Обробка IllegalArgumentException
     * Виникає при неправильних аргументах методів
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        Map<String, Object> response = createErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Неправильний аргумент",
            ex.getMessage()
        );

        log.error("Неправильний аргумент: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Обробка RuntimeException та інших непередбачених помилок
     * Ловить всі необроблені винятки для безпечної відповіді клієнту
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        Map<String, Object> response = createErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Внутрішня помилка сервера",
            ex.getMessage()
        );

        log.error("Необроблений RuntimeException: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * Обробка загальних Exception
     * Остання лінія захисту для будь-яких необроблених помилок
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> response = createErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Непередбачена помилка",
            "Виникла помилка при обробці запиту. Будь ласка, спробуйте пізніше."
        );

        log.error("Непередбачена помилка: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * Створює уніфікований формат JSON відповіді з помилкою
     *
     * @param status HTTP статус код
     * @param message Повідомлення про помилку
     * @param details Детальна інформація про помилку
     * @return Map з полями timestamp, status, message, details
     */
    private Map<String, Object> createErrorResponse(int status, String message, Object details) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", status);
        response.put("message", message);
        response.put("details", details);
        return response;
    }
}
