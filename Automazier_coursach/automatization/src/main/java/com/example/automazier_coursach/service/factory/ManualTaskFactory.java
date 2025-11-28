package com.example.automazier_coursach.service.factory;

import com.example.automazier_coursach.model.Script;
import com.example.automazier_coursach.service.ScriptExecutionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ScheduledFuture;

// ==========================================
// ПАТЕРН: Abstract Factory - Конкретна фабрика
// Призначення: Створення тасків для manually-triggered скриптів
// Місце застосування: Виконання скриптів за запитом користувача
// ==========================================

/**
 * Фабрика для створення manually-triggered тасків
 */
@Component("manualTaskFactory")
@Slf4j
@RequiredArgsConstructor
public class ManualTaskFactory implements TaskFactory {

    private final ScriptExecutionService executionService;

    /**
     * Створює Runnable для ручного виконання скрипта
     *
     * @param script Скрипт для виконання
     * @return Runnable таск
     */
    @Override
    public Runnable createTask(Script script) {
        log.info("Створення manually таску для скрипта: {}", script.getId());

        return () -> {
            log.info("Виконання manually таску для скрипта: {}", script.getId());
            executionService.executeScript(script);
        };
    }

    /**
     * Планування не підтримується для manually-triggered скриптів
     *
     * @param script Скрипт
     * @return null (manually скрипти не плануються)
     */
    @Override
    public ScheduledFuture<?> scheduleTask(Script script) {
        log.warn("Спроба запланувати manually скрипт: {}. Планування не підтримується.", script.getId());
        return null;
    }
}
