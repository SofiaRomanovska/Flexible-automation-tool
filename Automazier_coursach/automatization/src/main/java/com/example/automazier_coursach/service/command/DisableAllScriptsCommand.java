package com.example.automazier_coursach.service.command;

import com.example.automazier_coursach.model.ScriptStatus;
import com.example.automazier_coursach.service.ScriptCacheService;
import com.example.automazier_coursach.service.ScriptSchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// ==========================================
// ПАТЕРН: Command - Конкретна команда
// Призначення: Вимкнення всіх скриптів
// ==========================================

/**
 * Команда для вимкнення всіх скриптів
 */
@Slf4j
@RequiredArgsConstructor
public class DisableAllScriptsCommand implements ScriptCommand {

    private final ScriptCacheService cacheService;
    private final ScriptSchedulerService schedulerService;

    @Override
    public void execute() {
        cacheService.getAllScripts().forEach(script -> {
            script.setStatus(ScriptStatus.DISABLED);
            log.info("Скрипт {} вимкнено", script.getId());
        });

        // Скасувати всі заплановані завдання
        schedulerService.cancelAllSchedules();

        log.info("Усі скрипти вимкнено");
    }
}
