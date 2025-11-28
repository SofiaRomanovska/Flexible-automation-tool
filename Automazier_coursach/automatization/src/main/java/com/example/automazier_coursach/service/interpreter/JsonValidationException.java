package com.example.automazier_coursach.service.interpreter;

/**
 * Виключення для помилок валідації JSON скриптів
 */
public class JsonValidationException extends RuntimeException {

    public JsonValidationException(String message) {
        super(message);
    }

    public JsonValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
