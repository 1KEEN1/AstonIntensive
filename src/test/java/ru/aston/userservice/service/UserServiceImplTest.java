package ru.aston.userservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.aston.userservice.dto.UserRequestDto;
import ru.aston.userservice.entity.User;
import ru.aston.userservice.event.UserEvent;
import ru.aston.userservice.event.UserEventProducer;
import ru.aston.userservice.exception.ServiceException;
import ru.aston.userservice.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private UserEventProducer eventProducer;
    @InjectMocks private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Ivan", "ivan@example.com", 25);
        user.setId(1L);
        user.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("create(): сохраняет и шлёт CREATE в Kafka")
    void create_shouldSendEvent() {
        UserRequestDto dto = new UserRequestDto("Ivan", "ivan@example.com", 25);
        when(userRepository.existsByEmail("ivan@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user);

        userService.create(dto);

        ArgumentCaptor<UserEvent> captor = ArgumentCaptor.forClass(UserEvent.class);
        verify(eventProducer).send(captor.capture());
        assertThat(captor.getValue().getOperation()).isEqualTo("CREATE");
        assertThat(captor.getValue().getEmail()).isEqualTo("ivan@example.com");
    }

    @Test
    @DisplayName("delete(): удаляет и шлёт DELETE в Kafka")
    void delete_shouldSendEvent() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.delete(1L);

        verify(userRepository).delete(user);
        ArgumentCaptor<UserEvent> captor = ArgumentCaptor.forClass(UserEvent.class);
        verify(eventProducer).send(captor.capture());
        assertThat(captor.getValue().getOperation()).isEqualTo("DELETE");
        assertThat(captor.getValue().getEmail()).isEqualTo("ivan@example.com");
    }

    @Test
    @DisplayName("create(): дубликат email — исключение, событие не шлётся")
    void create_shouldThrow_whenDuplicate() {
        when(userRepository.existsByEmail("ivan@example.com")).thenReturn(true);
        assertThrows(ServiceException.class,
                () -> userService.create(new UserRequestDto("Ivan", "ivan@example.com", 25)));
        verify(eventProducer, never()).send(any());
    }
}