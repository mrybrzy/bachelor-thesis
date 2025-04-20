package com.iaib.tagarakendus.user;

import com.iaib.tagarakendus.exception.ApplicationException;
import com.iaib.tagarakendus.security.JwtTokenProvider;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper = (UserMapper) new UserMapperImpl();  // had to initialize it here, otherwise it threw error
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;


    public UserDto registerUser(CreateUserRequest request) {
        Optional<UserEntity> existingUser = userRepository.findUserEntityByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            log.error("User with this email already exists!");
            throw new ApplicationException("USER_ALREADY_EXISTS");
        }
        if (!Objects.equals(request.getPassword(), request.getPasswordRepeated())) {
            log.error("Password incorrect!");
            throw new ApplicationException("INCORRECT_PASSWORD");
        }
        if (!Objects.equals(request.getPassword(), request.getPasswordRepeated())) {
            log.error("Password incorrect!");
            throw new ApplicationException("INCORRECT_PASSWORD");
        }
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        UserEntity userEntity = new UserEntity();
        userEntity.setEmail(request.getEmail());
        userEntity.setName(request.getName());
        userEntity.setPasswordHash(encodedPassword);

        userEntity = userRepository.save(userEntity);

        log.info("Register successful!");
        return userMapper.toDto(userEntity);
    }

    public String login(LoginUserRequest request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            log.error("Username or password is not provided!");
            throw new ApplicationException("USERNAME_OR_PASSWORD_REQUIRED");
        }
        Optional<UserEntity> user = userRepository.findUserEntityByEmail(request.getEmail());
        if (user.isEmpty()) {
            log.error("Wrong username!");
            throw new ApplicationException("WRONG_USERNAME");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.get().getPasswordHash())) {
            log.error("Wrong password!");
            throw new ApplicationException("WRONG_PASSWORD");
        }
        log.info("Login successful!");
        return jwtTokenProvider.getToken(user.get());
    }

    public UserDto getUserByEmail(String email) {
        Optional<UserEntity> optionalUser = userRepository.findUserEntityByEmail(email);
        if (optionalUser.isPresent()) {
            return userMapper.toDto(optionalUser.get());
        }
        return null;
    }
    public Optional<UserEntity> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public boolean checkIfUserExists(Long userId) {
        Optional<UserEntity> user = userRepository.findUserEntityByUserId(userId);
        return user.isPresent();
    }

    public String isTokenValid(HttpServletRequest request) {
        String jwt = getTokenFromRequest(request);
        if (jwtTokenProvider.isTokenValid(jwt)) {
            return jwt;
        }
        return null;


    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring("Bearer ".length());
        }
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("JWT".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return null;
    }


    public UserDto getAuthenticatedUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;
        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }
        Optional<UserEntity> userEntityOptional = userRepository.findUserEntityByEmail(email);
        if (userEntityOptional.isPresent()) {
            return userMapper.toDto(userEntityOptional.get());
        }
        throw new ApplicationException("No Authentication found for email: " + email);
    }
}