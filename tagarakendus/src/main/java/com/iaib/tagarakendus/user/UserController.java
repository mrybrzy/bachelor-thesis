package com.iaib.tagarakendus.user;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

//   @PostMapping("/public/register")
//    public void registerUser(@RequestBody CreateUserRequest request) {
//        userService.registerUser(request);
//    }
//    @PostMapping("/public/login")
//    public String login(@RequestBody LoginUserRequest request) {
//        return userService.login(request);

    @GetMapping("/user/{username}")
    public UserDto getUserByUsername(@PathVariable("username") String username) {
        return userService.getUserByUsername(username);
    }

}

