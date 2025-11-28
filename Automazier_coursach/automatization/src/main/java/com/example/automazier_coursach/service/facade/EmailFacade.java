package com.example.automazier_coursach.service.facade;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

// ==========================================
// ПАТЕРН: Facade
// Призначення: Спрощення роботи з javax.mail API для відправки email
// Місце застосування: Використовується в SendEmailActionStrategy
// ==========================================

/**
 * Фасад для спрощеної відправки email через javax.mail
 * Приховує складність налаштування Session, Transport, MimeMessage
 */
@Component
@Slf4j
public class EmailFacade {

    @Value("${email.smtp.host}")
    private String smtpHost;

    @Value("${email.smtp.port}")
    private String smtpPort;

    @Value("${email.smtp.username}")
    private String smtpUsername;

    @Value("${email.smtp.password}")
    private String smtpPassword;

    /**
     * Відправити email (простий текст)
     *
     * @param to      Email отримувача
     * @param subject Тема листа
     * @param content Текст листа
     * @throws RuntimeException якщо відправка не вдалася
     */
    public void sendEmail(String to, String subject, String content) {
        try {
            // Налаштування властивостей SMTP
            Properties props = new Properties();
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.smtp.port", smtpPort);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");

            // Створення сесії з автентифікацією
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(smtpUsername, smtpPassword);
                }
            });

            // Створення повідомлення
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(smtpUsername));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(content);

            // Відправка
            Transport.send(message);

            log.info("Email Facade: успішно відправлено email на {} (тема: {})", to, subject);

        } catch (MessagingException e) {
            log.error("Email Facade: помилка відправки email на {}: {}", to, e.getMessage());
            throw new RuntimeException("Не вдалося відправити email: " + e.getMessage(), e);
        }
    }
}
