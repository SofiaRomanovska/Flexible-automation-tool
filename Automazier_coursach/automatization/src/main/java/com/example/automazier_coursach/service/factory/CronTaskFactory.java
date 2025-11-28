package com.example.automazier_coursach.service.factory;

import com.example.automazier_coursach.model.Script;
import com.example.automazier_coursach.service.ScriptExecutionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.util.concurrent.ScheduledFuture;

// ==========================================
// ПАТЕРН: Abstract Factory - Конкретна фабрика
// Призначення: Створення тасків для cron-triggered скриптів
// Місце застосування: Планування автоматичного виконання скриптів за розкладом
// ==========================================

/**
 * Фабрика для створення cron-triggered тасків
 */
@Component("cronTaskFactory")
@Slf4j
@RequiredArgsConstructor
public class CronTaskFactory implements TaskFactory {

    private final ScriptExecutionService executionService;
    private final TaskScheduler taskScheduler;

    /**
     * Створює Runnable для виконання cron скрипта
     *
     * @param script Скрипт для виконання
     * @return Runnable таск
     */
    @Override
    public Runnable createTask(Script script) {
        log.info("Створення cron таску для скрипта: {}", script.getId());

        return () -> {
            log.info("Виконання cron таску для скрипта: {} за розкладом: {}",
                    script.getId(), script.getTrigger().getExpression());
            executionService.executeScript(script);
        };
    }

    /**
     * Планує виконання cron скрипта за розкладом
     *
     * @param script Скрипт для планування
     * @return ScheduledFuture для управління завданням
     */
    @Override
    public ScheduledFuture<?> scheduleTask(Script script) {
        if (script.getTrigger() == null || script.getTrigger().getExpression() == null) {
            log.error("Неможливо запланувати cron скрипт без cron виразу: {}", script.getId());
            return null;
        }

        String cronExpression = script.getTrigger().getExpression();
        log.info("Планування cron скрипта: {} з виразом: {}", script.getId(), cronExpression);

        try {
            CronTrigger cronTrigger = new CronTrigger(cronExpression);
            Runnable task = createTask(script);
            ScheduledFuture<?> scheduledFuture = taskScheduler.schedule(task, cronTrigger);

            log.info("Cron скрипт {} успішно запланований", script.getId());
            return scheduledFuture;
        } catch (IllegalArgumentException e) {
            log.error("Невалідний cron вираз для скрипта {}: {}", script.getId(), e.getMessage());
            return null;
        }
    }
}
