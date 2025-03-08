package com.iaib.tagarakendus.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@ToString
public class LoginUserRequest {
    private String email;
    private String password;
}
