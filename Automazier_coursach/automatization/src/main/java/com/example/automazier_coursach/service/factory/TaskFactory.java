package com.example.automazier_coursach.service.factory;

import com.example.automazier_coursach.model.Script;

import java.util.concurrent.ScheduledFuture;

// ==========================================
// ПАТЕРН: Abstract Factory
// Призначення: Створення тасків (Runnable) для виконання скриптів з різними конфігураціями
// Місце застосування: Виконання скриптів (manually/cron)
// ==========================================

/**
 * Абстрактна фабрика для створення тасків виконання скриптів
 */
public interface TaskFactory {

    /**
     * Створює Runnable для виконання скрипта
     *
     * @param script Скрипт для виконання
     * @return Runnable таск
     */
    Runnable createTask(Script script);

    /**
     * Планує виконання скрипта (для cron)
     *
     * @param script Скрипт для планування
     * @return ScheduledFuture для управління завданням
     */
    ScheduledFuture<?> scheduleTask(Script script);
}
