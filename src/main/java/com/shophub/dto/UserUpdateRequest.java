package com.shophub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
        @NotBlank @Size(min = 2, max = 100) String firstName,
        @NotBlank @Size(min = 2, max = 100) String lastName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 3, max = 80) String username,
        @Pattern(regexp = "^$|^(0|84)[35789][0-9]{8}$") String phone,
        @Size(max = 2048) String image) {
    public UserUpdateRequest {
        firstName = trim(firstName);
        lastName = trim(lastName);
        email = trim(email);
        username = trim(username);
        phone = trim(phone);
        image = trim(image);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
