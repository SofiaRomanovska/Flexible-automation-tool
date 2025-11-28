package com.example.automazier_coursach.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Модель дії (action) яка виконується в скрипті
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScriptAction {

    /**
     * Тип дії (LOG, OPEN_FILE, DOWNLOAD, EMAIL)
     */
    private ActionType type;

    /**
     * Параметри для виконання дії
     *
     * Для LOG: {"message": "текст повідомлення"}
     * Для OPEN_FILE: {"filePath": "C:/path/to/file.txt"}
     * Для DOWNLOAD: {"url": "https://...", "savePath": "C:/path/to/save.zip"}
     * Для EMAIL: {"to": "email@example.com", "subject": "тема", "content": "вміст"}
     */
    private Map<String, Object> parameters;
}
