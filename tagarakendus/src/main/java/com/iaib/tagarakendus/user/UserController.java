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

            return true;
        } catch (Exception e) {
            log.error("Error during login process: {}", e.getMessage());
            return false; // You can customize the error message
        }
    }

    @PostMapping("/logout")
    public Boolean logout(HttpServletResponse response) {
        try {
            Cookie cookie = new Cookie("JWT", null); // Set the cookie value to null to delete it
            cookie.setHttpOnly(true);  // Prevent JavaScript access
            cookie.setSecure(true);    // Ensure cookie is sent over HTTPS
            cookie.setPath("/");       // Make it available for the whole domain
            cookie.setMaxAge(0);       // Expire the cookie immediately
            response.addCookie(cookie);  // Add the expired cookie to the response

            log.info("User logged out successfully, JWT cookie expired.");
            return true;
        } catch (Exception e) {
            log.error("Error during logout process: {}", e.getMessage());
            return false; // You can customize the error message
        }
    }


    @GetMapping("/validate-token")
    public String validateToken(HttpServletRequest request) {
        return userService.isTokenValid(request);
    }

    @GetMapping("/user/{username}")
    public UserDto getUserByUsername(@PathVariable("username") String username) {
        return userService.getUserByEmail(username);
    }

}
