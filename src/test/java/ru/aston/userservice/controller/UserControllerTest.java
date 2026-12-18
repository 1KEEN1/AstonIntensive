package ru.aston.userservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.aston.userservice.dto.UserRequestDto;
import ru.aston.userservice.dto.UserResponseDto;
import ru.aston.userservice.exception.ServiceException;
import ru.aston.userservice.service.UserService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private UserResponseDto sampleResponse() {
        return new UserResponseDto(1L, "Ivan", "ivan@test.com", 25, LocalDateTime.now());
    }

    @Test
    @DisplayName("POST /api/users — создаёт пользователя и возвращает 201")
    void create_shouldReturn201() throws Exception {
        UserRequestDto request = new UserRequestDto("Ivan", "ivan@test.com", 25);
        when(userService.create(any(UserRequestDto.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ivan"))
                .andExpect(jsonPath("$.email").value("ivan@test.com"));

        verify(userService).create(any(UserRequestDto.class));
    }

    @Test
    @DisplayName("POST /api/users — 400 при невалидном email")
    void create_shouldReturn400_whenEmailInvalid() throws Exception {
        UserRequestDto request = new UserRequestDto("Ivan", "not-an-email", 25);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("GET /api/users/{id} — возвращает пользователя")
    void getById_shouldReturnUser() throws Exception {
        when(userService.getById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ivan"));
    }

    @Test
    @DisplayName("GET /api/users/{id} — 404 если не найден")
    void getById_shouldReturn404_whenNotFound() throws Exception {
        when(userService.getById(99L)).thenThrow(new ServiceException("User with id 99 not found"));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User with id 99 not found"));
    }

    @Test
    @DisplayName("GET /api/users — возвращает список")
    void getAll_shouldReturnList() throws Exception {
        when(userService.getAll()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("ivan@test.com"));
    }

    @Test
    @DisplayName("PUT /api/users/{id} — обновляет пользователя")
    void update_shouldReturnUpdatedUser() throws Exception {
        UserRequestDto request = new UserRequestDto("Petr", "petr@test.com", 30);
        UserResponseDto updated = new UserResponseDto(1L, "Petr", "petr@test.com", 30, LocalDateTime.now());
        when(userService.update(eq(1L), any(UserRequestDto.class))).thenReturn(updated);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Petr"))
                .andExpect(jsonPath("$.age").value(30));
    }

    @Test
    @DisplayName("DELETE /api/users/{id} — возвращает 204")
    void delete_shouldReturn204() throws Exception {
        doNothing().when(userService).delete(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).delete(1L);
    }
}