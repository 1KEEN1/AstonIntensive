package ru.aston.notificationservice;

import com.icegreen.greenmail.configuration.GreenMailConfiguration;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import ru.aston.notificationservice.event.UserEvent;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(classes = NotificationServiceApplication.class)
@ActiveProfiles("notification service")
class KafkaNotificationIT {

    @Container
    static final KafkaContainer KAFKA =
            new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @RegisterExtension
    static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP)
            .withConfiguration(new GreenMailConfiguration().withDisabledAuthentication());

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("spring.kafka.consumer.auto-offset-reset", () -> "earliest");

        registry.add("spring.mail.host", () -> "localhost");
        registry.add("spring.mail.port", ServerSetupTest.SMTP::getPort);
        registry.add("spring.mail.username", () -> "no-reply@aston.ru");
        registry.add("spring.mail.password", () -> "");
        registry.add("spring.mail.properties.mail.smtp.auth", () -> "false");
        registry.add("spring.mail.properties.mail.smtp.starttls.enable", () -> "false");
    }

    @Autowired
    private KafkaTemplate<String, UserEvent> kafkaTemplate;

    private void sendEvent(UserEvent event) {
        kafkaTemplate.send("user-events", event.getEmail(), event);
    }

    @Test
    @DisplayName("Событие CREATE из Kafka → письмо 'аккаунт создан'")
    void createEvent_shouldSendWelcomeEmail() throws Exception {
        sendEvent(new UserEvent("CREATE", "new@test.com"));

        assertThat(greenMail.waitForIncomingEmail(10_000, 1)).isTrue();
        var messages = greenMail.getReceivedMessages();
        assertThat(messages[0].getAllRecipients()[0].toString()).isEqualTo("new@test.com");
        assertThat(messages[0].getContent().toString())
                .contains("Ваш аккаунт на сайте ваш сайт был успешно создан");
    }

    @Test
    @DisplayName("Событие DELETE из Kafka → письмо 'аккаунт удалён'")
    void deleteEvent_shouldSendGoodbyeEmail() throws Exception {
        sendEvent(new UserEvent("DELETE", "old@test.com"));

        assertThat(greenMail.waitForIncomingEmail(10_000, 1)).isTrue();
        var messages = greenMail.getReceivedMessages();
        assertThat(messages[0].getAllRecipients()[0].toString()).isEqualTo("old@test.com");
        assertThat(messages[0].getContent().toString())
                .contains("Здравствуйте! Ваш аккаунт был удалён");
    }
}