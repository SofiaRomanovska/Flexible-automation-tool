package com.example.automazier_coursach.service.strategy;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.Map;

// ==========================================
// ПАТЕРН: Strategy - Конкретна стратегія
// Призначення: Відкриття локального файлу через Desktop API
// ==========================================

/**
 * Стратегія для відкриття локального файлу
 */
@Component
@Slf4j
public class OpenFileActionStrategy implements ActionStrategy {

    @Override
    public void execute(Map<String, Object> parameters) {
        String filePath = (String) parameters.get("filePath");

        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new IOException("Файл не знайдено: " + filePath);
            }

            // Перевірка чи доступний Desktop (GUI режим)
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
                log.info("Action 'openFile': успішно відкрито {}", filePath);
            } else {
                // Headless режим (Docker) - просто логуємо
                log.info("Action 'openFile': файл існує {} (розмір: {} bytes). GUI недоступний, відкриття пропущено",
                    filePath, file.length());
            }

        } catch (IOException e) {
            throw new RuntimeException("Помилка відкриття файлу: " + e.getMessage(), e);
        }
    }
}
