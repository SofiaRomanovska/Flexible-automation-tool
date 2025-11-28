package com.example.automazier_coursach.service;

import com.example.automazier_coursach.dto.MostExecutedScriptDTO;
import com.example.automazier_coursach.dto.ScriptExecutionDTO;
import com.example.automazier_coursach.dto.StatisticsSummaryDTO;
import com.example.automazier_coursach.entity.ScriptExecutionEntity;
import com.example.automazier_coursach.mapper.ScriptExecutionMapper;
import com.example.automazier_coursach.repository.ScriptExecutionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервіс для роботи зі статистикою виконання скриптів
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class StatisticsService {

    private final ScriptExecutionRepository repository;
    private final ScriptExecutionMapper mapper;

    /**
     * Записує виконання скрипта в БД
     * @Transactional для забезпечення атомарності операції
     */
    @Transactional
    public void recordExecution(String scriptId, String scriptName, String status, String comment) {
        log.info("Отримано запис: scriptId={}, status={}", scriptId, status);

        ScriptExecutionEntity entity = ScriptExecutionEntity.builder()
            .scriptId(scriptId)
            .scriptName(scriptName)
            .timestamp(LocalDateTime.now())
            .status(status)
            .comment(comment)
            .build();

        ScriptExecutionEntity saved = repository.save(entity);
        log.info("Збережено запис статистики: id={}", saved.getId());
    }

    /**
     * Отримує зведену статистику
     * - Загальна кількість записів
     * - Кількість успішних виконань
     * - Кількість помилок
     * - Найчастіше виконуваний скрипт
     */
    public StatisticsSummaryDTO getSummary() {
        log.info("Запит статистики: summary");

        Long total = repository.count();
        Long successful = repository.countByStatus("SUCCESS");
        Long errors = repository.countByStatus("ERROR");

        // Найчастіше виконуваний скрипт
        List<Object[]> mostExecuted = repository.findMostExecutedScript(PageRequest.of(0, 1));
        MostExecutedScriptDTO mostExecutedDTO = null;

        if (!mostExecuted.isEmpty()) {
            Object[] row = mostExecuted.get(0);
            mostExecutedDTO = MostExecutedScriptDTO.builder()
                .scriptId((String) row[0])
                .scriptName((String) row[1])
                .executionCount((Long) row[2])
                .build();
        }

        return StatisticsSummaryDTO.builder()
            .totalRecords(total)
            .successfulScripts(successful)
            .errorScripts(errors)
            .mostExecutedScript(mostExecutedDTO)
            .build();
    }

    /**
     * Отримує останні N записів виконань
     * @param limit кількість записів (не використовується, завжди повертає 10)
     */
    public List<ScriptExecutionDTO> getRecentExecutions(int limit) {
        log.info("Запит статистики: recent (limit={})", limit);

        List<ScriptExecutionEntity> entities = repository.findTop10ByOrderByTimestampDesc();
        return mapper.toDTOList(entities);
    }
}
