package ru.aston.userservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.aston.userservice.dto.UserMapper;
import ru.aston.userservice.dto.UserRequestDto;
import ru.aston.userservice.dto.UserResponseDto;
import ru.aston.userservice.entity.User;
import ru.aston.userservice.event.UserEvent;
import ru.aston.userservice.event.UserEventProducer;
import ru.aston.userservice.exception.ServiceException;
import ru.aston.userservice.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserEventProducer eventProducer;

    public UserServiceImpl(UserRepository userRepository, UserEventProducer eventProducer) {
        this.userRepository = userRepository;
        this.eventProducer = eventProducer;
    }

    @Override
    @Transactional
    public UserResponseDto create(UserRequestDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ServiceException("User with email " + dto.getEmail() + " already exists");
        }
        User saved = userRepository.save(UserMapper.toEntity(dto));
        eventProducer.send(new UserEvent("CREATE", saved.getEmail()));
        return UserMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ServiceException("User with id " + id + " not found"));
        return UserMapper.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAll() {
        return userRepository.findAll().stream()
                .map(UserMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponseDto update(Long id, UserRequestDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ServiceException("User with id " + id + " not found"));

        if (!user.getEmail().equals(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
            throw new ServiceException("User with email " + dto.getEmail() + " already exists");
        }

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setAge(dto.getAge());
        return UserMapper.toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ServiceException("User with id " + id + " not found"));
        String email = user.getEmail();
        userRepository.delete(user);
        eventProducer.send(new UserEvent("DELETE", email));
    }
}