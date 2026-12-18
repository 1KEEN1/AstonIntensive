package ru.aston.userservice.dto;

import ru.aston.userservice.entity.User;

public final class UserMapper {

    private UserMapper() {}

    public static User toEntity(UserRequestDto dto) {
        return new User(dto.getName(), dto.getEmail(), dto.getAge());
    }

    public static UserResponseDto toDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getCreatedAt()
        );
    }
}