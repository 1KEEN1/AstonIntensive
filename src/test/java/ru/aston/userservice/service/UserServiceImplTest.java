package ru.aston.userservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.aston.userservice.dto.UserRequestDto;
import ru.aston.userservice.dto.UserResponseDto;
import ru.aston.userservice.entity.User;
import ru.aston.userservice.exception.ServiceException;
import ru.aston.userservice.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Ivan", "ivan@example.com", 25);
        user.setId(1L);
        user.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("create(): успешно сохраняет пользователя")
    void create_shouldSaveUser() {
        UserRequestDto dto = new UserRequestDto("Ivan", "ivan@example.com", 25);
        when(userRepository.existsByEmail("ivan@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponseDto result = userService.create(dto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("ivan@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("create(): кидает исключение при дубликате email")
    void create_shouldThrow_whenEmailExists() {
        UserRequestDto dto = new UserRequestDto("Ivan", "ivan@example.com", 25);
        when(userRepository.existsByEmail("ivan@example.com")).thenReturn(true);

        assertThrows(ServiceException.class, () -> userService.create(dto));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("getById(): возвращает пользователя, если найден")
    void getById_shouldReturnUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponseDto result = userService.getById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Ivan");
    }

    @Test
    @DisplayName("getById(): кидает исключение, если не найден")
    void getById_shouldThrow_whenNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> userService.getById(99L));
    }

    @Test
    @DisplayName("getAll(): возвращает список пользователей")
    void getAll_shouldReturnList() {
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserResponseDto> result = userService.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmail()).isEqualTo("ivan@example.com");
    }

    @Test
    @DisplayName("update(): обновляет пользователя")
    void update_shouldModifyUser() {
        UserRequestDto dto = new UserRequestDto("Petr", "petr@example.com", 30);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("petr@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponseDto result = userService.update(1L, dto);

        assertThat(result.getName()).isEqualTo("Petr");
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("update(): кидает исключение, если пользователь не найден")
    void update_shouldThrow_whenNotFound() {
        UserRequestDto dto = new UserRequestDto("Petr", "petr@example.com", 30);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ServiceException.class, () -> userService.update(99L, dto));
    }

    @Test
    @DisplayName("delete(): удаляет пользователя")
    void delete_shouldCallRepository() {
        when(userRepository.existsById(1L)).thenReturn(true);

        userService.delete(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    @DisplayName("delete(): кидает исключение, если пользователь не найден")
    void delete_shouldThrow_whenNotFound() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThrows(ServiceException.class, () -> userService.delete(99L));
        verify(userRepository, never()).deleteById(any());
    }
}