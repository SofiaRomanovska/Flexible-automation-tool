package com.example.automazier_coursach.model;

/**
 * Типи дій (actions) які можна виконувати в скрипті
 */
public enum ActionType {
    /**
     * Вивести повідомлення в лог (log.info)
     */
    LOG,

    /**
     * Відкрити локальний файл через Desktop.getDesktop().open()
     */
    OPEN_FILE,

    /**
     * Скачати файл за URL та зберегти локально
     */
    DOWNLOAD,

    /**
     * Відправити email через SMTP
     */
    EMAIL
}
