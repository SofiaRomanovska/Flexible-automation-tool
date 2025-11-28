package com.example.automazier_coursach.controller;

import com.example.automazier_coursach.dto.ScriptExecutionDTO;
import com.example.automazier_coursach.dto.StatisticsSummaryDTO;
import com.example.automazier_coursach.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Веб-контролер для відображення статистики виконання скриптів
 * Обслуговує HTML інтерфейс через Thymeleaf шаблони
 */
@Controller
@RequiredArgsConstructor
public class StatisticsWebController {

    private final StatisticsService service;

    /**
     * Головна сторінка зі статистикою
     * Відображає зведену інформацію та останні виконання скриптів
     *
     * @param model Spring MVC Model для передачі даних у view
     * @return назва Thymeleaf шаблону для рендерингу
     */
    @GetMapping("/")
    public String index(Model model) {
        // Отримуємо зведену статистику
        StatisticsSummaryDTO summary = service.getSummary();

        // Отримуємо останні 10 записів виконань
        List<ScriptExecutionDTO> recent = service.getRecentExecutions(10);

        // Передаємо дані в модель для відображення у шаблоні
        model.addAttribute("summary", summary);
        model.addAttribute("recentExecutions", recent);

        // Повертаємо назву шаблону (index.html)
        return "index";
    }
}
