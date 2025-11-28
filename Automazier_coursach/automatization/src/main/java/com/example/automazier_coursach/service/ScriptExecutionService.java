package com.example.automazier_coursach.service;

import com.example.automazier_coursach.model.Script;
import com.example.automazier_coursach.model.ScriptAction;
import com.example.automazier_coursach.service.strategy.ActionStrategy;
import com.example.automazier_coursach.service.strategy.ActionStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Сервіс для виконання скриптів
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ScriptExecutionService {

    private final ActionStrategyFactory actionStrategyFactory;
    private final StatisticsClientService statisticsClientService;

    /**
     * Виконує скрипт
     *
     * @param script Скрипт для виконання
     */
    public void executeScript(Script script) {
        log.info("Виконання скрипта: {} - {}", script.getId(), script.getName());

        boolean hasErrors = false;
        int actionIndex = 0;

        // Ітерація по всіх actions
        for (ScriptAction action : script.getActions()) {
            actionIndex++;
            try {
                log.info("Виконання action {} ({}/{}) для скрипта: {}",
                        action.getType(), actionIndex, script.getActions().size(), script.getId());

                // Отримати відповідну стратегію
                ActionStrategy strategy = actionStrategyFactory.getStrategy(action.getType());

                // Виконати стратегію
                strategy.execute(action.getParameters());

                log.info("Action {} успішно виконано для скрипта: {}", action.getType(), script.getId());

            } catch (Exception e) {
                hasErrors = true;
                log.error("Помилка виконання action '{}' для скрипта {}: {}",
                        action.getType(), script.getId(), e.getMessage(), e);
                // Продовжити виконання наступних actions
            }
        }

        // Визначення фінального статусу
        String finalStatus = hasErrors ? "ERROR" : "SUCCESS";
        String comment = hasErrors ? "Виконано з помилками" : null;

        log.info("Скрипт {} завершено зі статусом: {}", script.getId(), finalStatus);

        // Відправити статистику через StatisticsClientService
        statisticsClientService.recordExecution(script.getId(), script.getName(), finalStatus, comment);
    }
}
