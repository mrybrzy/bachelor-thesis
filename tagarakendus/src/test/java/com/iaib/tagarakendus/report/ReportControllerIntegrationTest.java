package com.iaib.tagarakendus.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.category.CategoryEntity;
import com.iaib.tagarakendus.category.CategoryRepository;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReportControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
    private BudgetEntity budget;

    @BeforeEach
    void setup() {
        UserEntity user = new UserEntity();
        user.setEmail("test@example.com");
        user.setName("test");
        user.setPasswordHash("hash");
        userRepository.saveAndFlush(user);

        CategoryEntity category = new CategoryEntity();
        category.setCategoryType("expense");
        category.setName("Food");
        categoryRepository.saveAndFlush(category);

        budget = new BudgetEntity();
        budget.setAuthor(user);
        budget.setBudgetType("expense");
        budget.setEstimate(new BigDecimal("1000.00"));
        budget.setDescription("Groceries for May");
        budget.setStartDate(LocalDate.of(2025, 5, 1));
        budget.setEndDate(LocalDate.of(2025, 5, 31));
        budget.setCategory(category);
        budget = budgetRepository.saveAndFlush(budget);
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void testGeneratePieChartReports() throws Exception {
        String budgetType = "income";
        String startDate = LocalDate.now().minusDays(30).format(formatter);
        String endDate = LocalDate.now().format(formatter);

        MvcResult result = mockMvc.perform(get("/api/report/pie-chart/{budgetType}", budgetType)
                        .param("startDate", startDate)
                        .param("endDate", endDate)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        String json = result.getResponse().getContentAsString();
        List<ReportPieChartDto> list = objectMapper.readerForListOf(ReportPieChartDto.class).readValue(json);

        assertThat(list).isInstanceOf(List.class);
        if (!list.isEmpty()) {
            assertThat(list.getFirst()).isInstanceOf(ReportPieChartDto.class);
        }
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void testGenerateLineChartReports() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/report/line-chart/{budgetId}", budget.getBudgetId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        String json = result.getResponse().getContentAsString();
        List<ReportLineChartDto> list = objectMapper.readerForListOf(ReportLineChartDto.class).readValue(json);
        assertThat(list).isInstanceOf(List.class);
        if (!list.isEmpty()) {
            assertThat(list.getFirst()).isInstanceOf(ReportLineChartDto.class);
        }
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void testGenerateDoubleBarChartReports() throws Exception {
        String budgetType = "expense";
        String startDate = LocalDate.now().minusMonths(1).format(formatter);
        String endDate = LocalDate.now().format(formatter);

        MvcResult result = mockMvc.perform(get("/api/report/double-bar-chart/{budgetType}", budgetType)
                        .param("startDate", startDate)
                        .param("endDate", endDate)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        String json = result.getResponse().getContentAsString();
        List<ReportDoubleBarChartDto> list = objectMapper.readerForListOf(ReportDoubleBarChartDto.class).readValue(json);
        assertThat(list).isInstanceOf(List.class);
        if (!list.isEmpty()) {
            assertThat(list.getFirst()).isInstanceOf(ReportDoubleBarChartDto.class);
        }
    }
}
