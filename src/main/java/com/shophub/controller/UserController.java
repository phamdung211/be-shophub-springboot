package com.shophub.controller;

import com.shophub.dto.UserDto;
import com.shophub.dto.UserUpdateRequest;
import com.shophub.model.ApiResponse;
import com.shophub.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api/users/me")
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping
    public ApiResponse<UserDto> getProfile(HttpServletRequest request) {
        return ApiResponse.success(users.getProfile(request.getUserPrincipal(), isLoopback(request)));
    }

    @PutMapping
    public ApiResponse<UserDto> updateProfile(HttpServletRequest request,
                                              @Valid @RequestBody UserUpdateRequest update) {
        return ApiResponse.success(users.updateProfile(request.getUserPrincipal(), isLoopback(request), update));
    }

    private boolean isLoopback(HttpServletRequest request) {
        return switch (request.getRemoteAddr()) {
            case "127.0.0.1", "::1", "0:0:0:0:0:0:0:1" -> true;
            default -> false;
        };
    }
}
