package com.example.automazier_coursach.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO для передачі даних про виконання скрипта через REST API
 */
@Data
@Builder
public class ScriptExecutionDTO {
    private Long id;

    @NotBlank(message = "scriptId є обов'язковим полем")
    private String scriptId;

    @NotBlank(message = "scriptName є обов'язковим полем")
    private String scriptName;

    private LocalDateTime timestamp;

    @NotBlank(message = "status є обов'язковим полем")
    private String status;

    @Size(max = 500, message = "Коментар не може перевищувати 500 символів")
    private String comment;
}
