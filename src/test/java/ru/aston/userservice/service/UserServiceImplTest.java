package ru.aston.userservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.aston.userservice.dao.UserDao;
import ru.aston.userservice.entity.User;
import ru.aston.userservice.exception.ServiceException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Ivan", "ivan@example.com", 25);
        user.setId(1L);
    }

    @Test
    @DisplayName("create(): успешно сохраняет пользователя")
    void create_shouldSaveUser() {
        when(userDao.save(any(User.class))).thenReturn(user);

        User result = userService.create(user);

        assertThat(result).isEqualTo(user);
        verify(userDao, times(1)).save(user);
    }

    @Test
    @DisplayName("create(): кидает исключение при пустом email")
    void create_shouldThrow_whenEmailBlank() {
        User invalid = new User("Ivan", "  ", 25);

        assertThrows(ServiceException.class, () -> userService.create(invalid));
        verify(userDao, never()).save(any());
    }

    @Test
    @DisplayName("getById(): возвращает пользователя, если найден")
    void getById_shouldReturnUser() {
        when(userDao.findById(1L)).thenReturn(Optional.of(user));

        Optional<User> result = userService.getById(1L);

        assertThat(result).isPresent().contains(user);
        verify(userDao).findById(1L);
    }

    @Test
    @DisplayName("getById(): возвращает Optional.empty, если не найден")
    void getById_shouldReturnEmpty_whenNotFound() {
        when(userDao.findById(99L)).thenReturn(Optional.empty());

        assertThat(userService.getById(99L)).isEmpty();
    }

    @Test
    @DisplayName("getById(): кидает исключение при невалидном id")
    void getById_shouldThrow_whenIdInvalid() {
        assertThrows(ServiceException.class, () -> userService.getById(0L));
        assertThrows(ServiceException.class, () -> userService.getById(null));
        verifyNoInteractions(userDao);
    }

    @Test
    @DisplayName("update(): обновляет пользователя")
    void update_shouldCallDao() {
        userService.update(user);
        verify(userDao).update(user);
    }

    @Test
    @DisplayName("update(): кидает исключение без id")
    void update_shouldThrow_whenIdNull() {
        User withoutId = new User("Petr", "p@e.com", 30);
        assertThrows(ServiceException.class, () -> userService.update(withoutId));
        verify(userDao, never()).update(any());
    }

    @Test
    @DisplayName("delete(): вызывает DAO")
    void delete_shouldCallDao() {
        userService.delete(1L);
        verify(userDao).deleteById(1L);
    }

    @Test
    @DisplayName("getAll(): возвращает список пользователей")
    void getAll_shouldReturnList() {
        when(userDao.findAll()).thenReturn(List.of(user));
        List<User> result = userService.getAll();
        assertThat(result).hasSize(1).containsExactly(user);
    }
}