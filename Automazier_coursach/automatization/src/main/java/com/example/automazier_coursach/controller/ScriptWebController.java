package com.example.automazier_coursach.controller;

import com.example.automazier_coursach.model.Script;
import com.example.automazier_coursach.model.ScriptStatus;
import com.example.automazier_coursach.model.TriggerType;
import com.example.automazier_coursach.service.ScriptCacheService;
import com.example.automazier_coursach.service.ScriptSchedulerService;
import com.example.automazier_coursach.service.command.*;
import com.example.automazier_coursach.service.factory.ManualTaskFactory;
import com.example.automazier_coursach.service.interpreter.JsonValidationException;
import com.example.automazier_coursach.service.interpreter.ScriptInterpreter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Веб-контролер для управління скриптами
 */
@Controller
@Slf4j
@RequiredArgsConstructor
public class ScriptWebController {

    private final ScriptCacheService cacheService;
    private final ScriptInterpreter scriptInterpreter;
    private final ScriptCommandInvoker commandInvoker;
    private final ManualTaskFactory manualTaskFactory;
    private final ScriptSchedulerService schedulerService;

    /**
     * Відображення головної сторінки зі списком скриптів
     */
    @GetMapping("/")
    public String index(Model model) {
        log.info("Відображення головної сторінки");
        model.addAttribute("scripts", cacheService.getAllScripts());
        return "index";
    }

    /**
     * Завантаження JSON скрипта
     * Використовує ПАТЕРН: Interpreter для парсингу JSON
     */
    @PostMapping("/upload")
    public String uploadScript(@RequestParam("file") MultipartFile file,
                               RedirectAttributes redirectAttributes) {
        log.info("Отримано запит на завантаження скрипта: {}", file.getOriginalFilename());

        if (file.isEmpty()) {
            log.warn("Спроба завантажити порожній файл");
            redirectAttributes.addFlashAttribute("errorMessage", "Файл порожній");
            return "redirect:/";
        }

        try {
            // Читання вмісту файлу
            String jsonContent = new String(file.getBytes(), StandardCharsets.UTF_8);
            log.debug("JSON вміст файлу: {}", jsonContent);

            // ПАТЕРН: Interpreter - парсинг JSON у об'єкт Script
            Script script = scriptInterpreter.interpret(jsonContent);

            // Перевірка чи скрипт з таким ID вже існує
            if (cacheService.getScript(script.getId()).isPresent()) {
                log.warn("Скрипт з ID {} вже існує в кеші", script.getId());
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Скрипт з ID '" + script.getId() + "' вже існує");
                return "redirect:/";
            }

            // Додавання скрипта в кеш
            cacheService.addScript(script);
            log.info("Скрипт {} успішно додано в кеш", script.getId());

            // Якщо це cron скрипт і він увімкнений - запланувати виконання
            if (script.getStatus() == ScriptStatus.ENABLED &&
                script.getTrigger() != null &&
                script.getTrigger().getType() == TriggerType.CRON) {
                schedulerService.scheduleScript(script);
            }

            redirectAttributes.addFlashAttribute("successMessage",
                    "Скрипт '" + script.getName() + "' успішно завантажено");

        } catch (JsonValidationException e) {
            log.error("Помилка валідації JSON: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Помилка валідації: " + e.getMessage());
        } catch (IOException e) {
            log.error("Помилка читання файлу: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Помилка читання файлу");
        } catch (Exception e) {
            log.error("Неочікувана помилка завантаження скрипта: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Неочікувана помилка: " + e.getMessage());
        }

        return "redirect:/";
    }

    /**
     * Увімкнути/вимкнути конкретний скрипт
     * Використовує ПАТЕРН: Command для керування станом скрипта
     */
    @PostMapping("/toggle/{id}")
    public String toggleScript(@PathVariable String id, RedirectAttributes redirectAttributes) {
        log.info("Отримано запит на toggle скрипта: {}", id);

        Optional<Script> scriptOpt = cacheService.getScript(id);
        if (scriptOpt.isEmpty()) {
            log.warn("Скрипт {} не знайдено", id);
            redirectAttributes.addFlashAttribute("errorMessage", "Скрипт не знайдено");
            return "redirect:/";
        }

        Script script = scriptOpt.get();
        ScriptCommand command;

        // ПАТЕРН: Command - вибір команди на основі поточного статусу
        if (script.getStatus() == ScriptStatus.ENABLED) {
            command = new DisableScriptCommand(cacheService, schedulerService, id);
            log.info("Створено команду DisableScriptCommand для {}", id);
        } else {
            command = new EnableScriptCommand(cacheService, schedulerService, id);
            log.info("Створено команду EnableScriptCommand для {}", id);
        }

        // Виконання команди через Invoker
        commandInvoker.executeCommand(command);

        String newStatus = script.getStatus() == ScriptStatus.ENABLED ? "увімкнено" : "вимкнено";
        redirectAttributes.addFlashAttribute("successMessage",
                "Скрипт '" + script.getName() + "' " + newStatus);

        return "redirect:/";
    }

    /**
     * Масове увімкнення/вимкнення всіх скриптів
     * Використовує ПАТЕРН: Command для масового керування
     */
    @PostMapping("/toggleAll")
    public String toggleAllScripts(@RequestParam("action") String action,
                                   RedirectAttributes redirectAttributes) {
        log.info("Отримано запит на масове керування: {}", action);

        ScriptCommand command;

        // ПАТЕРН: Command - вибір команди на основі action параметра
        if ("enable".equals(action)) {
            command = new EnableAllScriptsCommand(cacheService, schedulerService);
            log.info("Створено команду EnableAllScriptsCommand");
        } else if ("disable".equals(action)) {
            command = new DisableAllScriptsCommand(cacheService, schedulerService);
            log.info("Створено команду DisableAllScriptsCommand");
        } else {
            log.warn("Невідомий action: {}", action);
            redirectAttributes.addFlashAttribute("errorMessage", "Невідома дія");
            return "redirect:/";
        }

        // Виконання команди через Invoker
        commandInvoker.executeCommand(command);

        String message = "enable".equals(action) ? "Всі скрипти увімкнено" : "Всі скрипти вимкнено";
        redirectAttributes.addFlashAttribute("successMessage", message);

        return "redirect:/";
    }

    /**
     * Ручне виконання скрипта
     * Використовує ПАТЕРН: Abstract Factory для створення таску
     */
    @PostMapping("/execute/{id}")
    public String executeScript(@PathVariable String id, RedirectAttributes redirectAttributes) {
        log.info("Отримано запит на ручне виконання скрипта: {}", id);

        Optional<Script> scriptOpt = cacheService.getScript(id);
        if (scriptOpt.isEmpty()) {
            log.warn("Скрипт {} не знайдено", id);
            redirectAttributes.addFlashAttribute("errorMessage", "Скрипт не знайдено");
            return "redirect:/";
        }

        Script script = scriptOpt.get();

        try {
            // ПАТЕРН: Abstract Factory - створення manually таску
            Runnable task = manualTaskFactory.createTask(script);
            log.info("Створено manually таск для скрипта: {}", id);

            // Виконання таску в окремому потоці
            new Thread(task).start();
            log.info("Запущено виконання скрипта {} в окремому потоці", id);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Скрипт '" + script.getName() + "' запущено на виконання");

        } catch (Exception e) {
            log.error("Помилка виконання скрипта {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Помилка виконання скрипта: " + e.getMessage());
        }

        return "redirect:/";
    }

    /**
     * Видалення скрипта
     */
    @PostMapping("/delete/{id}")
    public String deleteScript(@PathVariable String id, RedirectAttributes redirectAttributes) {
        log.info("Отримано запит на видалення скрипта: {}", id);

        Optional<Script> scriptOpt = cacheService.getScript(id);
        if (scriptOpt.isEmpty()) {
            log.warn("Скрипт {} не знайдено", id);
            redirectAttributes.addFlashAttribute("errorMessage", "Скрипт не знайдено");
            return "redirect:/";
        }

        Script script = scriptOpt.get();
        String scriptName = script.getName();

        // Скасувати планування якщо скрипт був запланований
        schedulerService.cancelSchedule(id);

        // Видалити з кешу
        cacheService.removeScript(id);
        log.info("Скрипт {} видалено з кешу", id);

        redirectAttributes.addFlashAttribute("successMessage",
                "Скрипт '" + scriptName + "' видалено");

        return "redirect:/";
    }
}
