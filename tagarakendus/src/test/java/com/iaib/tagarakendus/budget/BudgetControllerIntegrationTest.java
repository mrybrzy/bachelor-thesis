package com.iaib.tagarakendus.budget;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iaib.tagarakendus.category.CategoryDto;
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BudgetControllerIntegrationTest {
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

    private UserEntity user;
    private BudgetEntity budget;
    private CategoryEntity category;

    @AfterEach
    void tearDown() {
        budgetRepository.deleteAll();
        userRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @BeforeEach
    void setUp() {
        user = new UserEntity();
        user.setEmail("test@example.com");
        user.setName("test");
        user.setPasswordHash("hash");
        userRepository.save(user);

        category = new CategoryEntity();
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
    }


    @Test
    @WithMockUser(username = "test@example.com")
    void createBudget_ShouldReturnCreatedBudget() throws Exception {
        BudgetDto budgetDto = new BudgetDto(
                null,
                "test@example.com",
                "expense",
                new BigDecimal("1000.00"),
                new BigDecimal("0.00"),
                new BigDecimal("0.00"),
                new CategoryDto(category.getCategoryId(), "Food", "expense", null, null, user.getEmail()),
                "Groceries for May",
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 31),
                false
        );

        mockMvc.perform(post("/api/budget")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(budgetDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.budgetType").value("expense"))
                .andExpect(jsonPath("$.estimate").value(BigDecimal.valueOf(1000.00)))
                .andExpect(jsonPath("$.category.name").value("Food"));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void getBudgetById_ShouldReturnBudget() throws Exception {
        budgetRepository.save(budget);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/budget/{budgetId}", budget.getBudgetId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budgetType").value(budget.getBudgetType()));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void searchBudgets_ShouldReturnList() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/search")
                        .param("budgetType", "expense")
                        .param("startDate", "2025-05-01")
                        .param("endDate", "2025-05-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
