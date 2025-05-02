package com.iaib.tagarakendus.user;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@ToString
public class CreateUserRequest {
    private String email;
    private String name;
    private String password;
    private String passwordRepeated;
}
