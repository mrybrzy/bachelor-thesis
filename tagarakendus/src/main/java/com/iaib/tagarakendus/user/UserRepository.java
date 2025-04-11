package com.iaib.tagarakendus.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findUserEntityByUserId(Long userId);

    Optional<UserEntity> findUserEntityByEmail(String email);
}