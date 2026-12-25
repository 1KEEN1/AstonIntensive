package ru.aston.notificationservice.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.aston.notificationservice.event.UserEvent;
import ru.aston.notificationservice.service.EmailService;

@Component
public class UserEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserEventConsumer.class);

    private final EmailService emailService;

    public UserEventConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "${app.kafka.user-events-topic}",
            groupId = "${spring.kafka.consumer.group-id}")
    public void handle(UserEvent event) {
        log.info("Received user event: {}", event);

        String subject;
        String text;

        switch (event.getOperation().toUpperCase()) {
            case "CREATE" -> {
                subject = "Добро пожаловать!";
                text = "Здравствуйте! Ваш аккаунт на сайте ваш сайт был успешно создан.";
            }
            case "DELETE" -> {
                subject = "Аккаунт удалён";
                text = "Здравствуйте! Ваш аккаунт был удалён.";
            }
            default -> {
                log.warn("Unknown operation: {}", event.getOperation());
                return;
            }
        }

        emailService.sendEmail(event.getEmail(), subject, text);
    }
}