package com.shophub.service;

import com.shophub.dto.UserDto;
import com.shophub.dto.UserUpdateRequest;
import com.shophub.entity.UserEntity;
import com.shophub.exception.ApiRequestException;
import com.shophub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;

@Service
public class UserService {
    private final UserRepository users;
    private final Long localUserId;

    public UserService(UserRepository users, Environment environment,
                       @Value("${shophub.profile.local-user-id:0}") long localUserId) {
        this.users = users;
        this.localUserId = environment.matchesProfiles("dev") && localUserId > 0 ? localUserId : null;
    }

    @Transactional(readOnly = true)
    public UserDto getProfile(Principal principal, boolean localRequest) {
        return UserDto.from(findCurrentUser(principal, localRequest));
    }

    @Transactional
    public UserDto updateProfile(Principal principal, boolean localRequest, UserUpdateRequest request) {
        UserEntity user = findCurrentUser(principal, localRequest);
        if (users.existsByUsernameAndIdNot(request.username(), user.getId())
                || users.existsByEmailAndIdNot(request.email(), user.getId())) {
            throw duplicateProfile();
        }
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setUsername(request.username());
        user.setPhone(request.phone());
        if (request.image() != null) {
            user.setImageUrl(request.image());
        }
        try {
            return UserDto.from(users.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            throw duplicateProfile();
        }
    }

    private UserEntity findCurrentUser(Principal principal, boolean localRequest) {
        if (principal != null) {
            return users.findByUsername(principal.getName()).orElseThrow(this::userNotFound);
        }
        if (localRequest && localUserId != null) {
            return users.findById(localUserId).orElseThrow(this::userNotFound);
        }
        throw new ApiRequestException(HttpStatus.UNAUTHORIZED, "error.USER.authenticationRequired",
                "Cần xác thực để truy cập hồ sơ");
    }

    private ApiRequestException duplicateProfile() {
        return new ApiRequestException(HttpStatus.CONFLICT, "error.USER.duplicateProfile",
                "Email hoặc tên đăng nhập đã được sử dụng");
    }

    private ApiRequestException userNotFound() {
        return new ApiRequestException(HttpStatus.NOT_FOUND, "error.USER.notFound", "Không tìm thấy người dùng");
    }
}
