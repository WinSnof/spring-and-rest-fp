package com.service.booking.service.impl;

import com.service.booking.dto.*;
import com.service.booking.entity.User;
import com.service.booking.mapper.UserMapper;
import com.service.booking.repository.UserRepository;
import com.service.booking.security.JwtUtil;
import com.service.booking.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    @Transactional
    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        User user = createEntity(request.getUsername(), request.getPassword(),
                request.getEmail(), request.getFullName(), "USER");

        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getUsername(), List.of(user.getRole()));
        return new AuthResponse(token, user.getUsername(), user.getRole());
    }

    @Transactional(readOnly = true)
    @Override
    public AuthResponse authenticate(AuthRequest request) {
        log.info("Authenticating user: {}", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(user.getUsername(), List.of(user.getRole()));
        return new AuthResponse(token, user.getUsername(), user.getRole());
    }

    @Transactional
    @Override
    public UserDto createUser(CreateUserRequest request) {
        log.info("Admin creating user: {}", request.getUsername());

        User user = createEntity(request.getUsername(), request.getPassword(),
                request.getEmail(), request.getFullName(), request.getRole());

        return userMapper.toDto(userRepository.save(user));
    }

    @Transactional
    @Override
    public UserDto updateUser(Long userId, UpdateUserRequest request) {
        log.info("Updating user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        userMapper.updateEntityFromDto(request, user);

        return userMapper.toDto(userRepository.save(user));
    }

    @Transactional
    @Override
    public void deleteUser(Long userId) {
        log.info("Deleting user with ID: {}", userId);
        
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }
        
        userRepository.deleteById(userId);
        log.info("User deleted successfully");
    }

    @Transactional(readOnly = true)
    @Override
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private User createEntity(String username, String rawPassword, String email, String fullName, String role) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalStateException("Username already exists: " + username);
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setEmail(email);
        user.setFullName(fullName);
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }
}

