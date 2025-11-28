package com.example.automazier_coursach.service.strategy;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

// ==========================================
// ПАТЕРН: Strategy - Конкретна стратегія
// Призначення: Виведення повідомлення в лог
// ==========================================

/**
 * Стратегія для виведення повідомлення в лог
 */
@Component
@Slf4j
public class LogActionStrategy implements ActionStrategy {

    @Override
    public void execute(Map<String, Object> parameters) {
        String message = (String) parameters.get("message");
        log.info("Action 'log': {}", message);
    }
}
