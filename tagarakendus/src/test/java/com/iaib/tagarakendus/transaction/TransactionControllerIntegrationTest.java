package com.iaib.tagarakendus.transaction;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.category.CategoryEntity;
import com.iaib.tagarakendus.category.CategoryRepository;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TransactionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private UserEntity testUser;
    private BudgetEntity budget;


    @AfterEach
    void tearDown() {
        transactionRepository.deleteAll();
        budgetRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    @BeforeEach
    void setUp() {
        testUser = new UserEntity();
        testUser.setEmail("test@example.com");
        testUser.setPasswordHash("hashed");
        testUser.setName("Test User");
        userRepository.save(testUser);

        CategoryEntity category = new CategoryEntity();
        category.setCategoryType("expense");
        category.setName("Food");
        categoryRepository.save(category);

        budget = new BudgetEntity();
        budget.setAuthor(testUser);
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
    void testCreateTransaction() throws Exception {
        TransactionDto dto = new TransactionDto(null, testUser.getEmail(), budget.getBudgetId(), BigDecimal.TEN, "", null);

        mockMvc.perform(post("/api/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").exists())
                .andExpect(jsonPath("$.userEmail").value(testUser.getEmail()))
                .andExpect(jsonPath("$.amount").value(10.0))
                .andExpect(jsonPath("$.description").value(""))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void testGetTransactionsByBudgetId() throws Exception {
        TransactionDto t1 = new TransactionDto(null, testUser.getEmail(), budget.getBudgetId(), BigDecimal.TEN, "Transaction 1", LocalDateTime.now());
        TransactionDto t2 = new TransactionDto(null, testUser.getEmail(), budget.getBudgetId(), BigDecimal.TEN, "Transaction 2", LocalDateTime.now());

        mockMvc.perform(post("/api/transaction")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(t1))).andExpect(status().isCreated());

        mockMvc.perform(post("/api/transaction")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(t2))).andExpect(status().isCreated());

        mockMvc.perform(get("/api/transaction/{budgetId}", budget.getBudgetId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].description").value("Transaction 1"))
                .andExpect(jsonPath("$[1].description").value("Transaction 2"));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void testDeleteTransaction() throws Exception {
        TransactionDto transaction1 = new TransactionDto(
                null,
                testUser.getEmail(),
                budget.getBudgetId(),
                BigDecimal.TEN,
                "Transaction 1",
                LocalDateTime.now()
        );

        String response = mockMvc.perform(post("/api/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transaction1)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long transactionId = objectMapper.readTree(response).get("transactionId").asLong();

        mockMvc.perform(delete("/api/transaction/{transactionId}", transactionId))
                .andExpect(status().isOk());
    }
}
