package com.iaib.tagarakendus.user;

import com.iaib.tagarakendus.security.JwtTokenProvider;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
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

    public UserDto addUser(UserDto user) {
        UserEntity userEntity = userMapper.toEntity(user);
        userEntity = userRepository.save(userEntity);
        return userMapper.toDto(userEntity);
    }

    public UserDto registerUser(CreateUserRequest request) {
        Optional<UserEntity> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            log.error("User with this email already exists!");
            throw new IllegalArgumentException("User with this username already exists!");
        }
        if (!Objects.equals(request.getPassword(), request.getPasswordRepeated())) {
            log.error("Password incorrect!");
            throw new IllegalArgumentException("Password incorrect!");
        }
        if (!Objects.equals(request.getPassword(), request.getPasswordRepeated())) {
            log.error("Password incorrect!");
            throw new IllegalArgumentException("Password incorrect!");
        }
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        UserDto user = new UserDto(request.getEmail(), request.getName(), encodedPassword);
        log.info("Register successful!");
        return addUser(user);
    }

    public String login(LoginUserRequest request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            log.error("Username or password is not provided!");
            throw new RuntimeException("Username or password is not provided!");
        }
        Optional<UserEntity> user = userRepository.findByEmail(request.getEmail());
        if (user.isEmpty()) {
            log.error("Wrong username!");
            throw new RuntimeException("Wrong username!");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.get().getPasswordHash())) {
            log.error("Wrong password!");
            throw new RuntimeException("Wrong password!");
        }
        log.info("Login successful!");
        return jwtTokenProvider.getToken(user.get());
    }

    public UserDto getUserByEmail(String email) {
        List<UserDto> userDtos = userMapper.toDtoList(userRepository.findAll());
        UserDto match = null;
        for (UserDto userDto : userDtos) {
            if (userDto.email().equals(email)) {
                match = userDto;
            }
        }
        return match;
    }

    public boolean checkIfUserExists(String email) {
        Optional<UserEntity> user = userRepository.findByEmail(email);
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


    public String getAuthenticatedUserEmail() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }
}