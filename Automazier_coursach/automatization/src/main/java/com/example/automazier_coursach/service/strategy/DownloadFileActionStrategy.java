package com.example.automazier_coursach.service.strategy;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;

// ==========================================
// ПАТЕРН: Strategy - Конкретна стратегія
// Призначення: Завантаження файлу за URL
// ==========================================

/**
 * Стратегія для завантаження файлу за URL
 */
@Component
@Slf4j
public class DownloadFileActionStrategy implements ActionStrategy {

    @Override
    public void execute(Map<String, Object> parameters) {
        String url = (String) parameters.get("url");
        String savePath = (String) parameters.get("savePath");

        try {
            // Створюємо батьківські директорії якщо їх немає
            var targetPath = Paths.get(savePath);
            if (targetPath.getParent() != null) {
                Files.createDirectories(targetPath.getParent());
            }

            // Завантажуємо файл
            try (InputStream in = new URL(url).openStream()) {
                Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
                log.info("Файл існує після копіювання? {}", Files.exists(targetPath));
                log.info("Абсолютний шлях файлу: {}", targetPath.toAbsolutePath());
            }

            log.info("Action 'download': завантажено {} → {}", url, savePath);

        } catch (IOException e) {
            throw new RuntimeException("Помилка завантаження файлу: " + savePath, e);
        }
    }
}
