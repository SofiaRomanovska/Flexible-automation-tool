package com.example.automazier_coursach.service;

import com.example.automazier_coursach.model.Script;
import com.example.automazier_coursach.model.TriggerType;
import com.example.automazier_coursach.service.factory.CronTaskFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

/**
 * Сервіс для управління cron завданнями
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ScriptSchedulerService {

    private final CronTaskFactory cronTaskFactory;
    private final ConcurrentHashMap<String, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();

    /**
     * Планує виконання cron скрипта
     *
     * @param script Скрипт для планування
     */
    public void scheduleScript(Script script) {
        if (script.getTrigger() == null || script.getTrigger().getType() != TriggerType.CRON) {
            log.warn("Спроба запланувати скрипт {} з невалідним тригером. Тільки CRON скрипти можуть бути заплановані.",
                    script.getId());
            return;
        }

        // Якщо скрипт вже запланований - спочатку скасувати
        if (scheduledTasks.containsKey(script.getId())) {
            log.info("Скрипт {} вже запланований. Перепланування...", script.getId());
            cancelSchedule(script.getId());
        }

        log.info("Планування cron скрипта: {} з виразом: {}",
                script.getId(), script.getTrigger().getExpression());

        try {
            ScheduledFuture<?> scheduledFuture = cronTaskFactory.scheduleTask(script);

            if (scheduledFuture != null) {
                scheduledTasks.put(script.getId(), scheduledFuture);
                log.info("Cron скрипт {} успішно запланований", script.getId());
            } else {
                log.error("Не вдалося запланувати cron скрипт {}", script.getId());
            }
        } catch (Exception e) {
            log.error("Помилка планування cron скрипта {}: {}", script.getId(), e.getMessage(), e);
        }
    }

    /**
     * Скасовує планування скрипта
     *
     * @param scriptId ID скрипта
     */
    public void cancelSchedule(String scriptId) {
        ScheduledFuture<?> scheduledFuture = scheduledTasks.get(scriptId);

        if (scheduledFuture == null) {
            log.warn("Спроба скасувати планування для скрипта {}, який не запланований", scriptId);
            return;
        }

        log.info("Скасування планування для скрипта: {}", scriptId);

        try {
            boolean cancelled = scheduledFuture.cancel(false);
            scheduledTasks.remove(scriptId);

            if (cancelled) {
                log.info("Планування для скрипта {} успішно скасовано", scriptId);
            } else {
                log.warn("Не вдалося скасувати планування для скрипта {} (можливо вже виконується)", scriptId);
            }
        } catch (Exception e) {
            log.error("Помилка скасування планування для скрипта {}: {}", scriptId, e.getMessage(), e);
        }
    }

    /**
     * Перепланує виконання скрипта (скасовує старе планування і створює нове)
     *
     * @param script Скрипт для перепланування
     */
    public void rescheduleScript(Script script) {
        log.info("Перепланування скрипта: {}", script.getId());

        cancelSchedule(script.getId());
        scheduleScript(script);
    }

    /**
     * Перевіряє, чи скрипт запланований
     *
     * @param scriptId ID скрипта
     * @return true якщо скрипт запланований
     */
    public boolean isScheduled(String scriptId) {
        return scheduledTasks.containsKey(scriptId);
    }

    /**
     * Скасовує всі заплановані скрипти
     */
    public void cancelAllSchedules() {
        log.info("Скасування всіх запланованих скриптів. Всього: {}", scheduledTasks.size());

        scheduledTasks.keySet().forEach(this::cancelSchedule);

        log.info("Всі заплановані скрипти скасовано");
    }
}
