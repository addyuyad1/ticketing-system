package com.ticketing.userservice.repository;

import com.ticketing.userservice.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserRepository extends JpaRepository<UserAccount, UUID> {

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    java.util.Optional<UserAccount> findByEmail(String email);
}
