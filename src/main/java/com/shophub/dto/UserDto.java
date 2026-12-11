package com.shophub.dto;

import com.shophub.entity.UserEntity;
import java.time.LocalDateTime;
import java.util.Objects;

public record UserDto(Long id, String firstName, String lastName, String email, String username,
                      String image, String phone, String gender, LocalDateTime createdAt) {
    public static UserDto from(UserEntity user) {
        return new UserDto(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
                user.getUsername(), Objects.toString(user.getImageUrl(), ""), user.getPhone(),
                user.getGender(), user.getCreatedAt());
    }
}
