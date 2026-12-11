package ru.aston.userservice.service;

import ru.aston.userservice.dao.UserDao;
import ru.aston.userservice.entity.User;
import ru.aston.userservice.exception.ServiceException;

import java.util.List;
import java.util.Optional;

public class UserServiceImpl implements UserService {
    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public User create(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new ServiceException("Email must not be blank");
        }
        return userDao.save(user);
    }

    @Override
    public Optional<User> getById(Long id) {
        if (id == null || id <= 0) {
            throw new ServiceException("Id must be positive");
        }
        return userDao.findById(id);
    }

    @Override
    public List<User> getAll() {
        return userDao.findAll();
    }

    @Override
    public User update(User user) {
        if (user.getId() == null) {
            throw new ServiceException("Cannot update user without id");
        }
        userDao.update(user);
        return user;
    }

    @Override
    public void delete(Long id) {
        if (id == null || id <= 0) {
            throw new ServiceException("Id must be positive");
        }
        userDao.deleteById(id);
    }
}