package com.iaib.tagarakendus.user;

public record UserDto(Long userId, String email, String name, String passwordHash) {
}
