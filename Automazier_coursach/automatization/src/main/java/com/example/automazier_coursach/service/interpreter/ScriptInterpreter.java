package com.example.automazier_coursach.service.interpreter;

import com.example.automazier_coursach.model.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// ==========================================
// ПАТЕРН: Interpreter
// Призначення: Конвертація JSON файлу у об'єкт Script
// Місце застосування: Завантаження скрипта через веб-форму
// Використовує: Детальну валідацію з логуванням помилок
// ==========================================

/**
 * Інтерпретер для парсингу JSON скриптів у об'єкти Script
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ScriptInterpreter {

    private final ObjectMapper objectMapper;

    /**
     * Інтерпретує JSON у об'єкт Script з детальною валідацією та логуванням
     *
     * @param jsonContent JSON вміст скрипта
     * @return Розпарсений об'єкт Script
     * @throws JsonValidationException якщо JSON невалідний
     */
    public Script interpret(String jsonContent) {
        log.info("Парсинг JSON скрипта...");

        try {
            // Парсинг JSON
            JsonNode rootNode = objectMapper.readTree(jsonContent);

            // Валідація обов'язкових полів
            validateRequiredFields(rootNode);

            // Витяг даних
            String id = rootNode.get("id").asText();
            String name = rootNode.get("name").asText();

            log.info("Парсинг скрипта: id={}, name={}", id, name);

            // Парсинг trigger
            ScriptTrigger trigger = parseTrigger(rootNode.get("trigger"));

            // Парсинг actions
            List<ScriptAction> actions = parseActions(rootNode.get("actions"));

            // Створення об'єкта Script
            Script script = Script.builder()
                    .id(id)
                    .name(name)
                    .trigger(trigger)
                    .actions(actions)
                    .status(ScriptStatus.DISABLED)  // За замовчуванням вимкнено
                    .uploadedAt(LocalDateTime.now())
                    .build();

            log.info("JSON успішно інтерпретовано: id={}", id);
            return script;

        } catch (JsonValidationException e) {
            log.error("Помилка валідації JSON: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Помилка парсингу JSON: {}", e.getMessage());
            throw new JsonValidationException("Невалідний JSON: " + e.getMessage(), e);
        }
    }

    /**
     * Валідує наявність обов'язкових полів
     */
    private void validateRequiredFields(JsonNode rootNode) {
        if (!rootNode.has("id") || rootNode.get("id").asText().isEmpty()) {
            throw new JsonValidationException("Поле 'id' є обов'язковим і не може бути порожнім");
        }

        if (!rootNode.has("name") || rootNode.get("name").asText().isEmpty()) {
            throw new JsonValidationException("Поле 'name' є обов'язковим і не може бути порожнім");
        }

        if (!rootNode.has("trigger")) {
            throw new JsonValidationException("Поле 'trigger' є обов'язковим");
        }

        if (!rootNode.has("actions") || !rootNode.get("actions").isArray()) {
            throw new JsonValidationException("Поле 'actions' є обов'язковим і має бути масивом");
        }
    }

    /**
     * Парсить trigger з JSON
     */
    private ScriptTrigger parseTrigger(JsonNode triggerNode) {
        if (!triggerNode.has("type")) {
            throw new JsonValidationException("Поле 'trigger.type' є обов'язковим");
        }

        String typeStr = triggerNode.get("type").asText().toUpperCase();
        TriggerType type;

        try {
            type = TriggerType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            throw new JsonValidationException(
                    "Поле 'trigger.type' має бути 'manually' або 'cron', отримано: " + typeStr
            );
        }

        String expression = null;
        if (type == TriggerType.CRON) {
            if (!triggerNode.has("expression") || triggerNode.get("expression").asText().isEmpty()) {
                throw new JsonValidationException(
                        "Для 'trigger.type=cron' поле 'trigger.expression' є обов'язковим"
                );
            }
            expression = triggerNode.get("expression").asText();

            // Валідація cron expression
            try {
                CronExpression.parse(expression);
                log.info("Cron expression валідовано: {}", expression);
            } catch (IllegalArgumentException e) {
                throw new JsonValidationException(
                        "Невалідний cron expression: " + expression + ". Помилка: " + e.getMessage()
                );
            }
        }

        return ScriptTrigger.builder()
                .type(type)
                .expression(expression)
                .build();
    }

    /**
     * Парсить масив actions з JSON
     */
    private List<ScriptAction> parseActions(JsonNode actionsNode) {
        List<ScriptAction> actions = new ArrayList<>();

        if (actionsNode.size() == 0) {
            throw new JsonValidationException("Масив 'actions' не може бути порожнім");
        }

        int actionIndex = 0;
        for (JsonNode actionNode : actionsNode) {
            actionIndex++;

            if (!actionNode.has("type")) {
                throw new JsonValidationException(
                        "Action #" + actionIndex + ": поле 'type' є обов'язковим"
                );
            }

            String typeStr = actionNode.get("type").asText().toUpperCase();
            ActionType type;

            try {
                type = ActionType.valueOf(typeStr);
            } catch (IllegalArgumentException e) {
                throw new JsonValidationException(
                        "Action #" + actionIndex + ": невідомий тип '" + typeStr + "'. " +
                                "Допустимі: log, openFile, download, email"
                );
            }

            Map<String, Object> parameters = extractActionParameters(type, actionNode, actionIndex);

            actions.add(ScriptAction.builder()
                    .type(type)
                    .parameters(parameters)
                    .build());

            log.info("Розпарсено action #{}: type={}", actionIndex, type);
        }

        return actions;
    }

    /**
     * Витягує параметри для конкретного типу action
     */
    private Map<String, Object> extractActionParameters(ActionType type, JsonNode actionNode, int actionIndex) {
        Map<String, Object> params = new HashMap<>();

        // Перевірка наявності поля parameters
        if (!actionNode.has("parameters")) {
            throw new JsonValidationException(
                    "Action #" + actionIndex + ": поле 'parameters' є обов'язковим"
            );
        }

        JsonNode parametersNode = actionNode.get("parameters");

        switch (type) {
            case LOG -> {
                validateField(parametersNode, "message", "action 'log' #" + actionIndex);
                params.put("message", parametersNode.get("message").asText());
            }
            case OPEN_FILE -> {
                validateField(parametersNode, "filePath", "action 'openFile' #" + actionIndex);
                params.put("filePath", parametersNode.get("filePath").asText());
            }
            case DOWNLOAD -> {
                validateField(parametersNode, "url", "action 'download' #" + actionIndex);
                validateField(parametersNode, "savePath", "action 'download' #" + actionIndex);
                params.put("url", parametersNode.get("url").asText());
                params.put("savePath", parametersNode.get("savePath").asText());
            }
            case EMAIL -> {
                validateField(parametersNode, "to", "action 'email' #" + actionIndex);
                validateField(parametersNode, "subject", "action 'email' #" + actionIndex);
                validateField(parametersNode, "content", "action 'email' #" + actionIndex);
                params.put("to", parametersNode.get("to").asText());
                params.put("subject", parametersNode.get("subject").asText());
                params.put("content", parametersNode.get("content").asText());
            }
        }

        return params;
    }

    /**
     * Валідує наявність поля в JSON вузлі
     */
    private void validateField(JsonNode node, String fieldName, String context) {
        if (!node.has(fieldName) || node.get(fieldName).asText().isEmpty()) {
            throw new JsonValidationException(
                    String.format("Поле '%s' є обов'язковим для %s", fieldName, context)
            );
        }
    }
}
