package com.iaib.tagarakendus.user;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/public/register")
    public ResponseEntity<UserDto> registerUser(@RequestBody CreateUserRequest request) {
        log.info("Resister request is done");
        return new ResponseEntity<>(userService.registerUser(request), HttpStatus.CREATED);
    }

    @PostMapping("/public/login")
    public ResponseEntity<Void> login(@RequestBody LoginUserRequest request, HttpServletResponse response) {
        log.info("Login request received for user: {}", request.getEmail());
        try {
            String token = userService.login(request);

            log.info("Token generated successfully for user: {}", request.getEmail());
            Cookie cookie = new Cookie("JWT", token);
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setPath("/");
            cookie.setMaxAge(10 * 60);
            response.addCookie(cookie);
            log.info("Login successfully for user: {}", request.getEmail());
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error during login process: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    @PostMapping("/public/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        log.info("Logout request received");
        try {
            Cookie cookie = new Cookie("JWT", null);
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setPath("/");
            cookie.setMaxAge(0);
            response.addCookie(cookie);

            log.info("User logged out successfully, JWT cookie expired.");
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error during logout process: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }


    @GetMapping("/public/validate-token")
    public ResponseEntity<String> validateToken(HttpServletRequest request) {
        return new ResponseEntity<>(userService.isTokenValid(request), HttpStatus.OK);
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<UserDto> getUserByUsername(@PathVariable("username") String username) {
        return new ResponseEntity<>(userService.getUserByEmail(username), HttpStatus.OK);
    }

}
