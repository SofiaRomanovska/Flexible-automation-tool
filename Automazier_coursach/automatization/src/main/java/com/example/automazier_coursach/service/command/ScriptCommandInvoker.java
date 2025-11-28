package com.example.automazier_coursach.service.command;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Invoker для виконання команд керування скриптами
 */
@Component
@Slf4j
public class ScriptCommandInvoker {

    /**
     * Виконує передану команду
     *
     * @param command Команда для виконання
     */
    public void executeCommand(ScriptCommand command) {
        command.execute();
    }
}
