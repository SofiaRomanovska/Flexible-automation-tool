package com.example.automazier_coursach.service;

import com.example.automazier_coursach.model.Script;
import com.example.automazier_coursach.model.ScriptStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Сервіс для управління кешем скриптів в пам'яті
 */
@Service
@Slf4j
public class ScriptCacheService {

    private final ConcurrentHashMap<String, Script> scriptCache = new ConcurrentHashMap<>();

    /**
     * Додає скрипт до кешу
     */
    public void addScript(Script script) {
        scriptCache.put(script.getId(), script);
        log.info("Додано скрипт до кешу: id={}, name={}", script.getId(), script.getName());
    }

    /**
     * Отримує скрипт з кешу
     */
    public Optional<Script> getScript(String id) {
        return Optional.ofNullable(scriptCache.get(id));
    }

    /**
     * Видаляє скрипт з кешу
     */
    public void removeScript(String id) {
        Script removed = scriptCache.remove(id);
        if (removed != null) {
            log.info("Видалено скрипт з кешу: id={}", id);
        }
    }

    /**
     * Повертає всі скрипти з кешу
     */
    public Collection<Script> getAllScripts() {
        return scriptCache.values();
    }

    /**
     * Оновлює статус скрипта
     */
    public void updateScriptStatus(String id, ScriptStatus status) {
        Script script = scriptCache.get(id);
        if (script != null) {
            script.setStatus(status);
            log.info("Оновлено статус скрипта: id={}, status={}", id, status);
        }
    }
}
