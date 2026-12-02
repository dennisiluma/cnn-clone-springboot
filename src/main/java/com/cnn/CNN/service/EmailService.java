package com.cnn.CNN.service;


import com.cnn.CNN.entity.NotificationEntity;
import com.cnn.CNN.repo.NotificationRepository;
import com.cnn.CNN.repo.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Value("${mail.from}")
    private String defaultFromEmail;


    public void sendHtmlEmail(String to, String subject, String templateName, Map<String, Object> variables) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    mimeMessage,
                    MimeMessageHelper.MULTIPART_MODE_RELATED,
                    StandardCharsets.UTF_8.name()
            );

            // Set up Thymeleaf context with variables
            Context context = new Context();
            if (variables != null) {
                context.setVariables(variables);
            }

            // Process template located at src/main/resources/templates/{templateName}.html
            String htmlContent = templateEngine.process(templateName, context);

            helper.setFrom(defaultFromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // true enables HTML parsing

            mailSender.send(mimeMessage);
            log.info("HTML email successfully sent to: {}", to);

            // Automatically persist an in-app notification if the recipient is a registered user
            saveInAppNotification(to, subject, templateName, variables);

        } catch (MessagingException e) {
            log.error("Failed to parse or send HTML email to {}: {}", to, e.getMessage());

        }
    }

    private void saveInAppNotification(String email, String subject, String templateName, Map<String, Object> variables) {
        try {
            // Check if this email belongs to a registered user in our system
            userRepository.findByUsernameOrEmail(email).ifPresent(user -> {
                String messageBody;
                String targetUrl = null;

                if ("new-article-template".equals(templateName)) {
                    messageBody = "New breaking story published: " + variables.getOrDefault("articleTitle", "Check out the latest news.");
                    targetUrl = "/articles/" + variables.get("articleSlug"); // Assuming slug is passed
                } else if ("welcome-template".equals(templateName)) {
                    messageBody = "Welcome to the news portal! Explore top headlines now.";
                    targetUrl = "/";
                } else {
                    messageBody = subject;
                }

                NotificationEntity notification = NotificationEntity.builder()
                        .recipient(user)
                        .title(subject)
                        .message(messageBody)
                        .targetUrl(targetUrl)
                        .isRead(false)
                        .build();

                notificationRepository.save(notification);
            });
        } catch (Exception e) {
            log.warn("Failed to save in-app notification for email {}: {}", email, e.getMessage());
        }
    }

}
