package com.example.automazier_coursach.service;

import com.example.automazier_coursach.dto.StatisticsRecordRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Сервіс для взаємодії зі Statistics API
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class StatisticsClientService {

    private final RestTemplate restTemplate;

    @Value("${statistics.service.url}")
    private String statisticsServiceUrl;

    /**
     * Записує виконання скрипта у Statistics сервіс
     *
     * @param scriptId   ID скрипта
     * @param scriptName Назва скрипта
     * @param status     Статус виконання (SUCCESS/ERROR)
     * @param comment    Опціональний коментар
     */
    public void recordExecution(String scriptId, String scriptName, String status, String comment) {
        log.info("Відправка статистики для скрипта: {} зі статусом: {}", scriptId, status);

        try {
            StatisticsRecordRequest request = StatisticsRecordRequest.builder()
                    .scriptId(scriptId)
                    .scriptName(scriptName)
                    .status(status)
                    .comment(comment)
                    .build();

            String url = statisticsServiceUrl + "/api/statistics/record";

            restTemplate.postForObject(url, request, Void.class);

            log.info("Статистика для скрипта {} успішно відправлена", scriptId);

        } catch (Exception e) {
            // Логувати помилку, але не падати - Statistics сервіс може бути недоступний
            log.error("Помилка відправки статистики для скрипта {}: {}. Statistics сервіс може бути недоступний.",
                    scriptId, e.getMessage());
            log.debug("Деталі помилки:", e);
        }
    }
}
