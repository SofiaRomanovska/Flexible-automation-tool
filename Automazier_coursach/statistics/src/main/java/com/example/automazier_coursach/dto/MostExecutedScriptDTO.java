package com.example.automazier_coursach.dto;

import lombok.Builder;
import lombok.Data;

/**
 * DTO для інформації про найчастіше виконуваний скрипт
 */
@Data
@Builder
public class MostExecutedScriptDTO {
    private String scriptId;
    private String scriptName;
    private Long executionCount;
}
