package com.ticketing.userservice.service;

import com.ticketing.common.exceptions.ConflictException;
import com.ticketing.common.exceptions.ResourceNotFoundException;
import com.ticketing.common.exceptions.UnauthorizedException;
import com.ticketing.userservice.dto.AuthResponse;
import com.ticketing.userservice.dto.CreateUserRequest;
import com.ticketing.userservice.dto.LoginRequest;
import com.ticketing.userservice.dto.UserResponse;
import com.ticketing.userservice.entity.UserAccount;
import com.ticketing.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("USER_EMAIL_EXISTS", "A user with the same email already exists");
        }
        if (userRepository.existsByPhone(request.phone())) {
            throw new ConflictException("USER_PHONE_EXISTS", "A user with the same phone already exists");
        }

        UserAccount userAccount = new UserAccount();
        userAccount.setEmail(request.email());
        userAccount.setPhone(request.phone());
        userAccount.setFullName(request.fullName());
        userAccount.setPasswordHash(passwordEncoder.encode(request.password()));
        userAccount.setRole("USER");

        UserAccount saved = userRepository.save(userAccount);
        return new AuthResponse(jwtService.generateToken(saved), "Bearer", toResponse(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        UserAccount user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("INVALID_CREDENTIALS", "Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("INVALID_CREDENTIALS", "Invalid email or password");
        }

        return new AuthResponse(jwtService.generateToken(user), "Bearer", toResponse(user));
    }

    @Transactional(readOnly = true)
    public UserResponse get(UUID userId) {
        return userRepository.findById(userId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found for id " + userId));
    }

    UserResponse toResponse(UserAccount userAccount) {
        return new UserResponse(
                userAccount.getId(),
                userAccount.getEmail(),
                userAccount.getPhone(),
                userAccount.getFullName(),
                userAccount.getRole(),
                userAccount.getCreatedAt()
        );
    }
}
