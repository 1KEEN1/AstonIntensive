package ru.aston.userservice.service;

import ru.aston.userservice.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserService {
    User create(User user);
    Optional<User> getById(Long id);
    List<User> getAll();
    User update(User user);
    void delete(Long id);
}