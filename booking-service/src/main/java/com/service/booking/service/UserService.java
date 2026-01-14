package com.service.booking.service;

import com.service.booking.dto.*;
import com.service.booking.entity.User;
import org.springframework.transaction.annotation.Transactional;

public interface UserService {
    @Transactional
    AuthResponse register(RegisterRequest request);

    @Transactional(readOnly = true)
    AuthResponse authenticate(AuthRequest request);

    @Transactional
    UserDto createUser(CreateUserRequest request);

    @Transactional
    UserDto updateUser(Long userId, UpdateUserRequest request);

    @Transactional
    void deleteUser(Long userId);

    @Transactional(readOnly = true)
    User getUserByUsername(String username);
}
