package com.example.automazier_coursach.service.strategy;

import com.example.automazier_coursach.model.ActionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Фабрика для вибору стратегії виконання action
 */
@Component
@RequiredArgsConstructor
public class ActionStrategyFactory {

    private final LogActionStrategy logStrategy;
    private final OpenFileActionStrategy openFileStrategy;
    private final DownloadFileActionStrategy downloadStrategy;
    private final SendEmailActionStrategy emailStrategy;

    /**
     * Повертає відповідну стратегію для типу action
     *
     * @param type Тип action
     * @return Відповідна стратегія
     */
    public ActionStrategy getStrategy(ActionType type) {
        return switch (type) {
            case LOG -> logStrategy;
            case OPEN_FILE -> openFileStrategy;
            case DOWNLOAD -> downloadStrategy;
            case EMAIL -> emailStrategy;
        };
    }
}
