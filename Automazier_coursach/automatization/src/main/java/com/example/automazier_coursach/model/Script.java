package com.example.automazier_coursach.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Основна модель скрипта автоматизації
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Script {

    /**
     * Унікальний ідентифікатор скрипта (задається користувачем в JSON)
     */
    private String id;

    /**
     * Назва скрипта
     */
    private String name;

    /**
     * Налаштування тригеру (manually або cron)
     */
    private ScriptTrigger trigger;

    /**
     * Список дій для виконання
     */
    private List<ScriptAction> actions;

    /**
     * Поточний статус скрипта (ENABLED/DISABLED)
     */
    private ScriptStatus status;

    /**
     * Час завантаження скрипта в систему
     */
    private LocalDateTime uploadedAt;
}
