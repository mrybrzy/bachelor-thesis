package com.iaib.tagarakendus.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private CreateUserRequest createUserRequest;
    private LoginUserRequest loginUserRequest;
    private UserEntity user;

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @BeforeEach
    void setUp() {
        createUserRequest = new CreateUserRequest();
        createUserRequest.setEmail("testuser@example.com");
        createUserRequest.setName("testuser");
        createUserRequest.setPassword("password123");
        createUserRequest.setPasswordRepeated("password123");

        loginUserRequest = new LoginUserRequest();
        loginUserRequest.setEmail("testuser@example.com");
        loginUserRequest.setPassword("password123");

        user = new UserEntity();
        user.setEmail("testuser@example.com");
        user.setName("testuser");
        user.setPasswordHash(passwordEncoder.encode("password123"));
    }

    @Test
    void testLoginFailed() throws Exception {
        mockMvc.perform(post("/api/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginUserRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testRegisterUser() throws Exception {
        mockMvc.perform(post("/api/public/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createUserRequest)))
                .andExpect(status().isCreated());
    }

    @Test
    void testLoginUser() throws Exception {
        userRepository.save(user);

        mockMvc.perform(post("/api/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginUserRequest)))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("JWT"));
    }

    @Test
    void testValidateToken() throws Exception {
        userRepository.save(user);

        var loginResponse = mockMvc.perform(post("/api/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginUserRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String jwtToken = loginResponse.getResponse().getCookie("JWT").getValue();

        mockMvc.perform(get("/api/public/validate-token")
                        .cookie(new Cookie("JWT", jwtToken)))
                .andExpect(status().isOk())
                .andExpect(content().string(jwtToken));
    }


    @Test
    void testLogout() throws Exception {
        mockMvc.perform(post("/api/public/logout"))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("JWT", 0));
    }
}
