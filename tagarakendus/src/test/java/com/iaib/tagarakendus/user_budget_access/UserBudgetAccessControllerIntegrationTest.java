package com.iaib.tagarakendus.user_budget_access;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.category.CategoryEntity;
import com.iaib.tagarakendus.category.CategoryRepository;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserBudgetAccessControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private UserEntity addedUser;
    private BudgetEntity budget;


    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @BeforeEach
    void setUp() {
        UserEntity user = new UserEntity();
        user.setEmail("test@example.com");
        user.setName("test");
        user.setPasswordHash("hash");
        userRepository.save(user);

        addedUser = new UserEntity();
        addedUser.setEmail("added@example.com");
        addedUser.setName("added");
        addedUser.setPasswordHash("hash");
        userRepository.save(addedUser);

        CategoryEntity category = new CategoryEntity();
        category.setCategoryType("expense");
        category.setName("Food");
        categoryRepository.save(category);

        budget = new BudgetEntity();
        budget.setAuthor(user);
        budget.setBudgetType("expense");
        budget.setEstimate(new BigDecimal("1000.00"));
        budget.setDescription("Groceries for May");
        budget.setStartDate(LocalDate.of(2025, 5, 1));
        budget.setEndDate(LocalDate.of(2025, 5, 31));
        budget.setCategory(category);
        budgetRepository.save(budget);
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void createUserBudgetAccess_shouldReturnCreated() throws Exception {
        UserBudgetAccessDto dto = new UserBudgetAccessDto(null, budget.getBudgetId(), addedUser.getEmail(), "editor");


        mockMvc.perform(post("/api/user-budget-access")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userEmail").value(addedUser.getEmail()))
                .andExpect(jsonPath("$.budgetId").value(budget.getBudgetId()))
                .andExpect(jsonPath("$.role").value("editor"));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void getUsersWithBudgetAccessByBudgetId_shouldReturnUsers() throws Exception {
        mockMvc.perform(get("/api/user-budget-access/users/{budgetId}", budget.getBudgetId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void searchBudgetsWithAccess_shouldReturnResults() throws Exception {
        mockMvc.perform(get("/api/search/user-budget-access")
                        .param("budgetType", "expense")
                        .param("startDate", LocalDate.now().minusDays(30).toString())
                        .param("endDate", LocalDate.now().toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}
