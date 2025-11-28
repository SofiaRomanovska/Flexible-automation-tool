package com.example.automazier_coursach.controller;

import com.example.automazier_coursach.model.Script;
import com.example.automazier_coursach.service.ScriptCacheService;
import com.example.automazier_coursach.service.factory.ManualTaskFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * REST API контролер для управління скриптами
 */
@RestController
@RequestMapping("/api/scripts")
@Slf4j
@RequiredArgsConstructor
public class ScriptApiController {

    private final ScriptCacheService cacheService;
    private final ManualTaskFactory manualTaskFactory;

    /**
     * Виконання скрипта через REST API
     * Використовує ПАТЕРН: Abstract Factory для створення таску
     *
     * @param id ID скрипта для виконання
     * @return ResponseEntity з результатом
     */
    @PostMapping("/execute/{id}")
    public ResponseEntity<Map<String, Object>> executeScript(@PathVariable String id) {
        log.info("REST API: Отримано запит на виконання скрипта: {}", id);

        Map<String, Object> response = new HashMap<>();

        // Перевірка існування скрипта
        Optional<Script> scriptOpt = cacheService.getScript(id);
        if (scriptOpt.isEmpty()) {
            log.warn("REST API: Скрипт {} не знайдено", id);
            response.put("success", false);
            response.put("message", "Скрипт з ID '" + id + "' не знайдено");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Script script = scriptOpt.get();

        try {
            // ПАТЕРН: Abstract Factory - створення manually таску
            Runnable task = manualTaskFactory.createTask(script);
            log.info("REST API: Створено manually таск для скрипта: {}", id);

            // Виконання таску в окремому потоці
            new Thread(task).start();
            log.info("REST API: Запущено виконання скрипта {} в окремому потоці", id);

            response.put("success", true);
            response.put("message", "Скрипт '" + script.getName() + "' запущено на виконання");
            response.put("scriptId", script.getId());
            response.put("scriptName", script.getName());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("REST API: Помилка виконання скрипта {}: {}", id, e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Помилка виконання скрипта: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Отримання інформації про скрипт
     *
     * @param id ID скрипта
     * @return ResponseEntity з даними скрипта
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getScript(@PathVariable String id) {
        log.info("REST API: Отримано запит на отримання інформації про скрипт: {}", id);

        Optional<Script> scriptOpt = cacheService.getScript(id);
        if (scriptOpt.isEmpty()) {
            log.warn("REST API: Скрипт {} не знайдено", id);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Скрипт не знайдено");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }

        Script script = scriptOpt.get();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("scriptId", script.getId());
        response.put("scriptName", script.getName());
        response.put("status", script.getStatus().toString());
        response.put("triggerType", script.getTrigger().getType().toString());
        if (script.getTrigger().getExpression() != null) {
            response.put("cronExpression", script.getTrigger().getExpression());
        }
        response.put("actionsCount", script.getActions().size());
        response.put("uploadedAt", script.getUploadedAt().toString());

        return ResponseEntity.ok(response);
    }

    /**
     * Отримання списку всіх скриптів
     *
     * @return ResponseEntity зі списком скриптів
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllScripts() {
        log.info("REST API: Отримано запит на отримання списку всіх скриптів");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("count", cacheService.getAllScripts().size());
        response.put("scripts", cacheService.getAllScripts());

        return ResponseEntity.ok(response);
    }
}
