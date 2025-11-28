package com.example.automazier_coursach.service.strategy;

import com.example.automazier_coursach.service.facade.EmailFacade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

// ==========================================
// ПАТЕРН: Strategy - Конкретна стратегія
// Призначення: Відправка email через Facade
// ==========================================

/**
 * Стратегія для відправки email
 * Використовує EmailFacade для спрощення роботи з javax.mail
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SendEmailActionStrategy implements ActionStrategy {

    private final EmailFacade emailFacade;

    @Override
    public void execute(Map<String, Object> parameters) {
        String to = (String) parameters.get("to");
        String subject = (String) parameters.get("subject");
        String content = (String) parameters.get("content");

        log.info("Action 'email': відправка на {} (тема: {})", to, subject);

        // Використання Facade для відправки email
        emailFacade.sendEmail(to, subject, content);

        log.info("Action 'email': успішно відправлено");
    }
}
