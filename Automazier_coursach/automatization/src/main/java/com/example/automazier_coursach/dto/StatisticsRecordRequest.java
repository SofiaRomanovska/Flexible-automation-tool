package com.example.automazier_coursach.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для відправки запису статистики в Statistics Service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsRecordRequest {

    /**
     * ID скрипта
     */
    @NotBlank(message = "Script ID не може бути порожнім")
    private String scriptId;

    /**
     * Назва скрипта
     */
    @NotBlank(message = "Назва скрипта не може бути порожньою")
    private String scriptName;

    /**
     * Статус виконання (SUCCESS або ERROR)
     */
    @NotBlank(message = "Статус не може бути порожнім")
    private String status;

    /**
     * Опціональний коментар
     */
    private String comment;
}
