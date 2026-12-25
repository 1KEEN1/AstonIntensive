package ru.aston.notificationservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.aston.notificationservice.dto.SendEmailRequest;
import ru.aston.notificationservice.service.EmailService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@ActiveProfiles("notificationservice")
class NotificationControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private EmailService emailService;

    @Test
    @DisplayName("POST /api/notifications/send — 202 и вызов emailService")
    void send_shouldReturn202() throws Exception {
        SendEmailRequest request = new SendEmailRequest("user@test.com", "Hello", "Body");

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted());

        verify(emailService).sendEmail("user@test.com", "Hello", "Body");
    }

    @Test
    @DisplayName("POST /api/notifications/send — 400 при невалидном email")
    void send_shouldReturn400_whenInvalid() throws Exception {
        SendEmailRequest request = new SendEmailRequest("bad", "", "");

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(emailService);
    }
}