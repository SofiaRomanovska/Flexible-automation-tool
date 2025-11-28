package com.example.automazier_coursach.controller;

import com.example.automazier_coursach.dto.ScriptExecutionDTO;
import com.example.automazier_coursach.dto.StatisticsSummaryDTO;
import com.example.automazier_coursach.service.StatisticsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API контролер для управління статистикою виконання скриптів
 * Надає endpoints для запису та отримання статистичних даних
 */
@RestController
@RequestMapping("/api/statistics")
@Slf4j
@RequiredArgsConstructor
public class StatisticsApiController {

    private final StatisticsService service;

    /**
     * Записує виконання скрипта в БД
     * Викликається мікросервісом Automatization після завершення скрипта
     *
     * @param request DTO з даними про виконання (scriptId, scriptName, status, comment)
     * @return 200 OK без тіла відповіді
     */
    @PostMapping("/record")
    public ResponseEntity<Void> recordExecution(@Valid @RequestBody ScriptExecutionDTO request) {
        service.recordExecution(
            request.getScriptId(),
            request.getScriptName(),
            request.getStatus(),
            request.getComment()
        );
        return ResponseEntity.ok().build();
    }

    /**
     * Отримує зведену статистику виконання скриптів
     * - Загальна кількість записів
     * - Кількість успішних виконань
     * - Кількість помилок
     * - Найчастіше виконуваний скрипт
     *
     * @return DTO зі зведеною статистикою
     */
    @GetMapping("/summary")
    public ResponseEntity<StatisticsSummaryDTO> getSummary() {
        return ResponseEntity.ok(service.getSummary());
    }

    /**
     * Отримує останні N записів виконання скриптів
     * Відсортовані за датою виконання (найновіші першими)
     *
     * @param limit кількість записів для повернення (за замовчуванням 10)
     * @return список DTO з останніми виконаннями
     */
    @GetMapping("/recent")
    public ResponseEntity<List<ScriptExecutionDTO>> getRecent(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(service.getRecentExecutions(limit));
    }
}
