package com.example.automazier_coursach.service.command;

import com.example.automazier_coursach.model.ScriptStatus;
import com.example.automazier_coursach.service.ScriptCacheService;
import com.example.automazier_coursach.service.ScriptSchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// ==========================================
// ПАТЕРН: Command - Конкретна команда
// Призначення: Вимкнення конкретного скрипта
// ==========================================

/**
 * Команда для вимкнення конкретного скрипта
 */
@Slf4j
@RequiredArgsConstructor
public class DisableScriptCommand implements ScriptCommand {

    private final ScriptCacheService cacheService;
    private final ScriptSchedulerService schedulerService;
    private final String scriptId;

    @Override
    public void execute() {
        cacheService.updateScriptStatus(scriptId, ScriptStatus.DISABLED);
        log.info("Скрипт {} вимкнено", scriptId);

        // Скасувати планування якщо скрипт був запланований
        schedulerService.cancelSchedule(scriptId);
    }
}
