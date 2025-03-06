package com.iaib.tagarakendus.user.controller;

import com.iaib.tagarakendus.user.dto.UserDto;
import com.iaib.tagarakendus.user.request.CreateUserRequest;
import com.iaib.tagarakendus.user.request.LoginUserRequest;
import com.iaib.tagarakendus.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/public/register")
    public void registerUser(@RequestBody CreateUserRequest request) {
        log.info("Resister request is done");
        userService.registerUser(request);
    }

    @PostMapping("/public/login")
    public String login(@RequestBody LoginUserRequest request) {
        log.info("Login request is done");
        return userService.login(request);
    }

    @GetMapping("/user/{username}")
    public UserDto getUserByUsername(@PathVariable("username") String username) {
        return userService.getUserByEmail(username);
    }
}
