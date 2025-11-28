package com.example.automazier_coursach.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для виконання скрипта через REST API
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScriptExecutionRequest {

    /**
     * ID скрипта для виконання
     */
    @NotBlank(message = "ID скрипта не може бути порожнім")
    private String scriptId;
}
