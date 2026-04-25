package com.ticketing.userservice.service;

import com.ticketing.common.exceptions.ConflictException;
import com.ticketing.common.exceptions.ResourceNotFoundException;
import com.ticketing.userservice.dto.CreateUserRequest;
import com.ticketing.userservice.dto.UserResponse;
import com.ticketing.userservice.entity.UserAccount;
import com.ticketing.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponse create(CreateUserRequest request) {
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

        return toResponse(userRepository.save(userAccount));
    }

    @Transactional(readOnly = true)
    public UserResponse get(UUID userId) {
        return userRepository.findById(userId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found for id " + userId));
    }

    private UserResponse toResponse(UserAccount userAccount) {
        return new UserResponse(
                userAccount.getId(),
                userAccount.getEmail(),
                userAccount.getPhone(),
                userAccount.getFullName(),
                userAccount.getCreatedAt()
        );
    }
}
