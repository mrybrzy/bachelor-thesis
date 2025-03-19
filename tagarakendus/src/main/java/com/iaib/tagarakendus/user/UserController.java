package com.iaib.tagarakendus.user;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
    public Boolean login(@RequestBody LoginUserRequest request, HttpServletResponse response) {
        log.info("Login request received for user: {}", request.getEmail());
        try {
            String token = userService.login(request);

            log.info("Token generated successfully for user: {}", request.getEmail());
            Cookie cookie = new Cookie("JWT", token);
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setPath("/");
            cookie.setMaxAge(24 * 60 * 60); // todo set cookie expiration to shorter

            response.addCookie(cookie);
            log.info("Login successfully for user: {}", request.getEmail());
            return true;
        } catch (Exception e) {
            log.error("Error during login process: {}", e.getMessage());
            return false;
        }
    }

    @PostMapping("/public/logout")
    public Boolean logout(HttpServletResponse response) {
        log.info("Logout request received");
        try {
            Cookie cookie = new Cookie("JWT", null);
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setPath("/");
            cookie.setMaxAge(0);
            response.addCookie(cookie);

            log.info("User logged out successfully, JWT cookie expired.");
            return true;
        } catch (Exception e) {
            log.error("Error during logout process: {}", e.getMessage());
            return false;
        }
    }


    @GetMapping("/public/validate-token")
    public String validateToken(HttpServletRequest request) {
        return userService.isTokenValid(request);
    }

    @GetMapping("/user/{username}")
    public UserDto getUserByUsername(@PathVariable("username") String username) {
        return userService.getUserByEmail(username);
    }

}
