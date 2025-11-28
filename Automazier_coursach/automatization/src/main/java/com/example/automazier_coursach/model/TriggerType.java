package com.example.automazier_coursach.model;

/**
 * Тип тригеру для виконання скрипта
 */
public enum TriggerType {
    /**
     * Ручне виконання - скрипт запускається тільки при натисканні кнопки
     */
    MANUALLY,

    /**
     * Cron виконання - скрипт запускається автоматично за розкладом
     */
    CRON
}
