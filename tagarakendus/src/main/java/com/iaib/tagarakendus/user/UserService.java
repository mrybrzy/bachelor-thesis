package com.iaib.tagarakendus.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserDto getUserByUsername(String username) {
        List<UserDto> userDtos = userMapper.toDtoList(userRepository.findAll());
        UserDto match = null;
        System.out.println("all " + userDtos);
        for (UserDto userDto : userDtos) {
            if (userDto.username().equals(username)) {
                match = userDto;
            }
        }
        return match;
    }

}
