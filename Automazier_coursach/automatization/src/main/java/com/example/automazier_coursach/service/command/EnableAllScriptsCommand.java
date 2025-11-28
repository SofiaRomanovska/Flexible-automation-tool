package com.example.automazier_coursach.service.command;

import com.example.automazier_coursach.model.ScriptStatus;
import com.example.automazier_coursach.model.TriggerType;
import com.example.automazier_coursach.service.ScriptCacheService;
import com.example.automazier_coursach.service.ScriptSchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// ==========================================
// ПАТЕРН: Command - Конкретна команда
// Призначення: Увімкнення всіх скриптів
// ==========================================

/**
 * Команда для увімкнення всіх скриптів
 */
@Slf4j
@RequiredArgsConstructor
public class EnableAllScriptsCommand implements ScriptCommand {

    private final ScriptCacheService cacheService;
    private final ScriptSchedulerService schedulerService;

    @Override
    public void execute() {
        cacheService.getAllScripts().forEach(script -> {
            script.setStatus(ScriptStatus.ENABLED);
            log.info("Скрипт {} увімкнено", script.getId());

            // Якщо це cron скрипт - запланувати його виконання
            if (script.getTrigger() != null && script.getTrigger().getType() == TriggerType.CRON) {
                schedulerService.scheduleScript(script);
            }
        });

        log.info("Усі скрипти увімкнено");
    }
}
