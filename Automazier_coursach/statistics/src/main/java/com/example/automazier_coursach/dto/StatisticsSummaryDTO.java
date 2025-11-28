package com.example.automazier_coursach.dto;

import lombok.Builder;
import lombok.Data;

/**
 * DTO для зведеної статистики виконання скриптів
 */
@Data
@Builder
public class StatisticsSummaryDTO {
    private Long totalRecords;
    private Long successfulScripts;
    private Long errorScripts;
    private MostExecutedScriptDTO mostExecutedScript;
}
