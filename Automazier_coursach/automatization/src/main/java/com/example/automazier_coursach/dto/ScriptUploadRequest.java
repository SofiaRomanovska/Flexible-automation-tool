package com.example.automazier_coursach.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для завантаження скрипта
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScriptUploadRequest {

    /**
     * Вміст JSON файлу скрипта
     */
    @NotBlank(message = "JSON вміст не може бути порожнім")
    private String jsonContent;
}
