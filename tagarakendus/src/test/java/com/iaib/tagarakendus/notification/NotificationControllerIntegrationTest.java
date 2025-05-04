package com.iaib.tagarakendus.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.category.CategoryEntity;
import com.iaib.tagarakendus.category.CategoryRepository;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.assertj.core.api.Assertions;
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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class NotificationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private NotificationEntity notification1;
    private NotificationEntity notification2;

    @Autowired
    private EntityManager entityManager;

    @AfterEach
    void tearDown() {
        notificationRepository.deleteAll();
        budgetRepository.deleteAll();
        userRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @BeforeEach
    void setup() {
        notificationRepository.deleteAll();

        UserEntity user = new UserEntity();
        user.setEmail("test@example.com");
        user.setName("test");
        user.setPasswordHash("hash");
        userRepository.save(user);

        CategoryEntity category = new CategoryEntity();
        category.setCategoryType("expense");
        category.setName("Food");
        categoryRepository.save(category);

        BudgetEntity budget = new BudgetEntity();
        budget.setAuthor(user);
        budget.setBudgetType("expense");
        budget.setEstimate(new BigDecimal("1000.00"));
        budget.setDescription("Groceries for May");
        budget.setStartDate(LocalDate.of(2025, 5, 1));
        budget.setEndDate(LocalDate.of(2025, 5, 31));
        budget.setCategory(category);
        budgetRepository.save(budget);

        notification1 = new NotificationEntity();
        notification1.setRecipient(user);
        notification1.setType("transactionAdded");
        notification1.setBudget(budget);
        notification1.setAmount(BigDecimal.valueOf(20.0));
        notification1.setRead(false);

        notification2 = new NotificationEntity();
        notification2.setRecipient(user);
        notification2.setBudget(budget);
        notification2.setType("userAdded");
        notification2.setRead(false);

        notificationRepository.saveAll(List.of(notification1, notification2));
        System.out.println(budgetRepository.findAll());
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void testGetNotifications_success() throws Exception {
        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void testMarkAllAsRead_success() throws Exception {
        List<Long> ids = List.of(notification1.getNotificationId(), notification2.getNotificationId());

        mockMvc.perform(post("/api/notifications/mark-all-read")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ids)))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        List<NotificationEntity> updated = notificationRepository.findAllById(ids);

        updated.forEach(notification -> {
            assertThat(notification.isRead()).isTrue();
        });
    }



    @Test
    @WithMockUser(username = "test@example.com")
    void testDeleteNotifications_success() throws Exception {
        mockMvc.perform(delete("/api/notifications"))
                .andExpect(status().isOk());

        assertThat(notificationRepository.findAll().isEmpty());
    }
}
