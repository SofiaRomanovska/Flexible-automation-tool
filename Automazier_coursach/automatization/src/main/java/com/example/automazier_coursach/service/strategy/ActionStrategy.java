package com.example.automazier_coursach.service.strategy;

import java.util.Map;

// ==========================================
// ПАТЕРН: Strategy
// Призначення: Виконання різних типів actions (log, openFile, download, email)
// Місце застосування: ScriptExecutionService
// ==========================================

/**
 * Інтерфейс стратегії для виконання різних типів дій в скрипті
 */
public interface ActionStrategy {

    /**
     * Виконує action з заданими параметрами
     *
     * @param parameters Мапа параметрів для action
     */
    void execute(Map<String, Object> parameters);
}
