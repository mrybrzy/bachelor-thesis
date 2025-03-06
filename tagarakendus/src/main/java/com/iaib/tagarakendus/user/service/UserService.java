package com.iaib.tagarakendus.user.service;

import com.iaib.tagarakendus.security.JwtTokenProvider;
import com.iaib.tagarakendus.user.dto.UserDto;
import com.iaib.tagarakendus.user.dto.UserMapper;
import com.iaib.tagarakendus.user.dto.UserMapperImpl;
import com.iaib.tagarakendus.user.entity.UserEntity;
import com.iaib.tagarakendus.user.repository.UserRepository;
import com.iaib.tagarakendus.user.request.CreateUserRequest;
import com.iaib.tagarakendus.user.request.LoginUserRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    // that mapper is null, do not know how to fix it in another way
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public void addUser(UserDto user) {
        UserEntity userEntity = userMapper.toEntity(user);
        userRepository.save(userEntity);
    }

    public void registerUser(CreateUserRequest request) {
        Optional<UserEntity> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            log.error("User with this email already exists!");
            //throw new ApplicationException("User with this username already exists!");
        }
        if (!Objects.equals(request.getPassword(), request.getPasswordRepeated())) {
            log.error("Password incorrect!");
           // throw new ApplicationException("Password incorrect!");
        }
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        UserDto user = new UserDto(request.getEmail(), request.getName(), encodedPassword);
        log.info("Register successful!");
        addUser(user);
    }

    public String login(LoginUserRequest request) { //todo error handling
        if (request.getEmail() == null || request.getPassword() == null) {
            log.error("Username or password is not provided!");
            //throw new ApplicationException("Username or password is not provided!");
        }

       Optional<UserEntity> user = userRepository.findByEmail(request.getEmail());
        if (user.isEmpty()) {
            log.error("Wrong username!");
           // throw new ApplicationException("Wrong username!");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.get().getPasswordHash())) {
            log.error("Wrong password!");
           // throw new ApplicationException("Wrong password!");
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
}