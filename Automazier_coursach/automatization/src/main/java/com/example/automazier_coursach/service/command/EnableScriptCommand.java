package com.example.automazier_coursach.service.command;

import com.example.automazier_coursach.model.Script;
import com.example.automazier_coursach.model.ScriptStatus;
import com.example.automazier_coursach.model.TriggerType;
import com.example.automazier_coursach.service.ScriptCacheService;
import com.example.automazier_coursach.service.ScriptSchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

// ==========================================
// ПАТЕРН: Command - Конкретна команда
// Призначення: Увімкнення конкретного скрипта
// ==========================================

/**
 * Команда для увімкнення конкретного скрипта
 */
@Slf4j
@RequiredArgsConstructor
public class EnableScriptCommand implements ScriptCommand {

    private final ScriptCacheService cacheService;
    private final ScriptSchedulerService schedulerService;
    private final String scriptId;

    @Override
    public void execute() {
        cacheService.updateScriptStatus(scriptId, ScriptStatus.ENABLED);
        log.info("Скрипт {} увімкнено", scriptId);

        // Якщо це cron скрипт - запланувати його виконання
        Optional<Script> scriptOpt = cacheService.getScript(scriptId);
        if (scriptOpt.isPresent()) {
            Script script = scriptOpt.get();
            if (script.getTrigger() != null && script.getTrigger().getType() == TriggerType.CRON) {
                schedulerService.scheduleScript(script);
            }
        }
    }
}
