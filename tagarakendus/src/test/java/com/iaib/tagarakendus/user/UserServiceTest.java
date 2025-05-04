package com.iaib.tagarakendus.user;

import com.iaib.tagarakendus.exception.ApplicationException;
import com.iaib.tagarakendus.security.JwtTokenProvider;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository mockUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private UserService userService;

    private CreateUserRequest createRequest;
    private LoginUserRequest loginRequest;
    private UserEntity userEntity;

    @BeforeEach
    void setUp() {
        createRequest = new CreateUserRequest();
        createRequest.setEmail("test@example.com");
        createRequest.setPassword("password123");
        createRequest.setPasswordRepeated("password123");
        createRequest.setName("John");

        loginRequest = new LoginUserRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password123");

        userEntity = new UserEntity();
        userEntity.setEmail("test@example.com");
        userEntity.setPasswordHash("encodedPasswordHash");
        userEntity.setName("John");
    }


    @Test
    void registerUser_successfulRegistration() {
        Mockito.when(mockUserRepository.findUserEntityByEmail("test@example.com"))
                .thenReturn(Optional.empty());
        Mockito.when(passwordEncoder.encode("password123")).thenReturn("encodedPwd");


        Mockito.when(mockUserRepository.save(Mockito.any(UserEntity.class)))
                .thenReturn(userEntity);

        UserDto result = userService.registerUser(createRequest);

        Assertions.assertEquals("test@example.com", result.email());
        Assertions.assertEquals("John", result.name());
    }

    @Test
    void registerUser_userWithEmailAlreadyExists() {
        Mockito.when(mockUserRepository.findUserEntityByEmail("test@example.com"))
                .thenReturn(Optional.of(userEntity));

        ApplicationException exception = Assertions.assertThrows(ApplicationException.class, () -> {
            userService.registerUser(createRequest);
        });

        Assertions.assertEquals("USER_ALREADY_EXISTS", exception.getMessage());
    }

    @Test
    void registerUser_incorrectPassword() {

        createRequest.setPassword("wrongPassword");
        Mockito.when(mockUserRepository.findUserEntityByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        ApplicationException exception = Assertions.assertThrows(ApplicationException.class, () -> {
            userService.registerUser(createRequest);
        });

        Assertions.assertEquals("INCORRECT_PASSWORD", exception.getMessage());
    }

    @Test
    void login_usernameNotProvided() {
        loginRequest.setEmail(null);
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class, () -> {
            userService.login(loginRequest);
        });

        Assertions.assertEquals("USERNAME_OR_PASSWORD_REQUIRED", exception.getMessage());
    }

    @Test
    void login_passwordNotProvided() {
        loginRequest.setPassword(null);
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class, () -> {
            userService.login(loginRequest);
        });

        Assertions.assertEquals("USERNAME_OR_PASSWORD_REQUIRED", exception.getMessage());
    }

    @Test
    void login_userNotFound() {
        loginRequest.setEmail("nonexistent@example.com");

        Mockito.when(mockUserRepository.findUserEntityByEmail("nonexistent@example.com"))
                .thenReturn(Optional.empty());

        ApplicationException exception = Assertions.assertThrows(ApplicationException.class, () -> {
            userService.login(loginRequest);
        });

        Assertions.assertEquals("WRONG_USERNAME", exception.getMessage());
    }

    @Test
    void login_incorrectPassword() {
        loginRequest.setPassword("wrongPassword123");

        Mockito.when(mockUserRepository.findUserEntityByEmail(userEntity.getEmail()))
                .thenReturn(Optional.of(userEntity));

        Mockito.when(passwordEncoder.matches("wrongPassword123", "encodedPasswordHash"))
                .thenReturn(false);

        ApplicationException exception = Assertions.assertThrows(ApplicationException.class, () -> {
            userService.login(loginRequest);
        });

        Assertions.assertEquals("WRONG_PASSWORD", exception.getMessage());
    }

    @Test
    void login_successfulLogin() {
        Mockito.when(mockUserRepository.findUserEntityByEmail("test@example.com"))
                .thenReturn(Optional.of(userEntity));

        Mockito.when(passwordEncoder.matches("password123", "encodedPasswordHash"))
                .thenReturn(true);

        Mockito.when(jwtTokenProvider.getToken(userEntity))
                .thenReturn("fake-jwt-token");

        String token = userService.login(loginRequest);

        Assertions.assertEquals("fake-jwt-token", token);
    }

    @Test
    void getUserByEmail_userFound() {
        Mockito.when(mockUserRepository.findUserEntityByEmail(userEntity.getEmail()))
                .thenReturn(Optional.of(userEntity));

        UserDto result = userService.getUserByEmail(userEntity.getEmail());

        Assertions.assertNotNull(result);
        Assertions.assertEquals(userEntity.getEmail(), result.email());
        Assertions.assertEquals("John", result.name());
    }

    @Test
    void getUserByEmail_userNotFound() {
        userEntity.setEmail("nonexistent@example.com");
        Mockito.when(mockUserRepository.findUserEntityByEmail(userEntity.getEmail()))
                .thenReturn(Optional.empty());

        UserDto result = userService.getUserByEmail(userEntity.getEmail());

        Assertions.assertNull(result);
    }


    @Test
    void isTokenValid_validToken() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        String token = "validToken";
        Mockito.when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        Mockito.when(jwtTokenProvider.isTokenValid(token)).thenReturn(true);

        String result = userService.isTokenValid(request);

        Assertions.assertEquals(token, result);
    }

    @Test
    void isTokenValid_invalidToken() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        String token = "invalidToken";
        Mockito.when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        Mockito.when(jwtTokenProvider.isTokenValid(token)).thenReturn(false);

        String result = userService.isTokenValid(request);

        Assertions.assertNull(result);
    }

    @Test
    void isTokenValid_noAuthorizationHeader() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getHeader("Authorization")).thenReturn(null);

        String result = userService.isTokenValid(request);

        Assertions.assertNull(result);
    }

    @Test
    void isTokenValid_noCookiesAndNoAuthorizationHeader() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getHeader("Authorization")).thenReturn(null);
        Mockito.when(request.getCookies()).thenReturn(null);

        String result = userService.isTokenValid(request);

        Assertions.assertNull(result);
    }

    @Test
    void isTokenValid_tokenFromCookies() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Cookie cookie = new Cookie("JWT", "cookieToken");
        Mockito.when(request.getCookies()).thenReturn(new Cookie[]{cookie});
        Mockito.when(jwtTokenProvider.isTokenValid("cookieToken")).thenReturn(true);

        String result = userService.isTokenValid(request);

        Assertions.assertEquals("cookieToken", result);
    }


    @Test
    void getAuthenticatedUser_userFound() {
        Authentication authentication = Mockito.mock(Authentication.class);
        UserDetails userDetails = Mockito.mock(UserDetails.class);
        Mockito.when(userDetails.getUsername()).thenReturn(userEntity.getEmail());
        Mockito.when(authentication.getPrincipal()).thenReturn(userDetails);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Mockito.when(mockUserRepository.findUserEntityByEmail(userEntity.getEmail()))
                .thenReturn(Optional.of(userEntity));

        UserDto result = userService.getAuthenticatedUser();

        Assertions.assertNotNull(result);
        Assertions.assertEquals(userEntity.getEmail(), result.email());
        Assertions.assertEquals(userEntity.getName(), result.name());
    }

    @Test
    void getAuthenticatedUser_userNotFound() {
        userEntity.setEmail("nonexistent@example.com");
        Authentication authentication = Mockito.mock(Authentication.class);
        UserDetails userDetails = Mockito.mock(UserDetails.class);
        Mockito.when(userDetails.getUsername()).thenReturn(userEntity.getEmail());
        Mockito.when(authentication.getPrincipal()).thenReturn(userDetails);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Mockito.when(mockUserRepository.findUserEntityByEmail(userEntity.getEmail()))
                .thenReturn(Optional.empty());

        ApplicationException exception = Assertions.assertThrows(ApplicationException.class, () -> {
            userService.getAuthenticatedUser();
        });
        Assertions.assertEquals("No Authentication found for email: " + userEntity.getEmail(), exception.getMessage());
    }

    @Test
    void getAuthenticatedUser_principalNotUserDetails() {
        Authentication authentication = Mockito.mock(Authentication.class);
        Mockito.when(authentication.getPrincipal()).thenReturn(userEntity.getEmail());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Mockito.when(mockUserRepository.findUserEntityByEmail(userEntity.getEmail()))
                .thenReturn(Optional.of(userEntity));

        UserDto result = userService.getAuthenticatedUser();

        Assertions.assertNotNull(result);
        Assertions.assertEquals(userEntity.getEmail(), result.email());
        Assertions.assertEquals(userEntity.getName(), result.name());
    }

}