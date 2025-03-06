package com.iaib.tagarakendus.user.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@ToString
public class CreateUserRequest {
    private String email;
    private String name;
    private String password;
    private String passwordRepeated;
}
