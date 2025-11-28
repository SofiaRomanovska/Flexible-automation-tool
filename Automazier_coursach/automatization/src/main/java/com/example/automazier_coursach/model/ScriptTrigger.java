package com.example.automazier_coursach.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Модель тригеру для виконання скрипта
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScriptTrigger {

    /**
     * Тип тригеру (MANUALLY або CRON)
     */
    private TriggerType type;

    /**
     * Cron вираз (обов'язковий тільки для type=CRON)
     * Приклад: "0 0 * * *" - щодня о півночі
     */
    private String expression;
}
