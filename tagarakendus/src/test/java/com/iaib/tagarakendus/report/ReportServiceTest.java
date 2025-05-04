package com.iaib.tagarakendus.report;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.category.CategoryDto;
import com.iaib.tagarakendus.category.CategoryEntity;
import com.iaib.tagarakendus.exception.ApplicationException;
import com.iaib.tagarakendus.transaction.TransactionDto;
import com.iaib.tagarakendus.transaction.TransactionService;
import com.iaib.tagarakendus.user.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {
    private static final String EXPENSE = "expense";

    @InjectMocks
    private ReportService reportService;

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private TransactionService transactionService;

    @Mock
    private BudgetService budgetService;

    private BudgetEntity previousBudget;
    private BudgetDto currentBudgetDto;
    private BudgetDto currentBudgetTwoDto;
    private BudgetDto previousBudgetDto;

    @BeforeEach
    void setUp() {
        UserEntity userEntity1 = new UserEntity();
        userEntity1.setUserId(1L);
        userEntity1.setEmail("user1@example.com");
        userEntity1.setPasswordHash("encodedPasswordHash");
        userEntity1.setName("John");

        CategoryEntity categoryEntity1 = new CategoryEntity();
        categoryEntity1.setCategoryId(1L);
        categoryEntity1.setName("Food");
        categoryEntity1.setCategoryType(EXPENSE);
        categoryEntity1.setAuthor(userEntity1);

        CategoryEntity categoryEntity2 = new CategoryEntity();
        categoryEntity2.setCategoryId(2L);
        categoryEntity2.setName("House");
        categoryEntity2.setCategoryType(EXPENSE);
        categoryEntity2.setAuthor(userEntity1);

        CategoryDto categoryDtoFood = new CategoryDto(
                1L, "Food", EXPENSE, null, null, "user@example.com"
        );
        CategoryDto categoryDtoHouse = new CategoryDto(
                2L, "House", EXPENSE, null, null, "user@example.com"
        );

        previousBudget = new BudgetEntity();
        previousBudget.setBudgetId(1L);
        previousBudget.setAuthor(userEntity1);
        previousBudget.setBudgetType(EXPENSE);
        previousBudget.setEstimate(BigDecimal.valueOf(100.0));
        previousBudget.setStartDate(LocalDate.of(2023, 1, 1));
        previousBudget.setEndDate(LocalDate.of(2023, 1, 31));
        previousBudget.setCategory(categoryEntity1);
        previousBudgetDto = new BudgetDto(previousBudget.getBudgetId(), previousBudget.getAuthor().getEmail(), previousBudget.getBudgetType(),
                previousBudget.getEstimate(), BigDecimal.TEN, BigDecimal.valueOf(90), categoryDtoFood, "", previousBudget.getStartDate(), previousBudget.getEndDate(), false);

        BudgetEntity currentBudget = new BudgetEntity();
        currentBudget.setBudgetId(2L);
        currentBudget.setAuthor(userEntity1);
        currentBudget.setBudgetType(EXPENSE);
        currentBudget.setEstimate(BigDecimal.valueOf(200.0));
        currentBudget.setStartDate(LocalDate.of(2023, 2, 1));
        currentBudget.setEndDate(LocalDate.of(2023, 2, 28));
        currentBudget.setCategory(categoryEntity1);
        currentBudgetDto = new BudgetDto(currentBudget.getBudgetId(), currentBudget.getAuthor().getEmail(), currentBudget.getBudgetType(),
                currentBudget.getEstimate(), BigDecimal.valueOf(90), BigDecimal.valueOf(110), categoryDtoFood, "", currentBudget.getStartDate(), currentBudget.getEndDate(), false);


        BudgetEntity currentBudgetTwo = new BudgetEntity();
        currentBudgetTwo.setBudgetId(3L);
        currentBudgetTwo.setAuthor(userEntity1);
        currentBudgetTwo.setBudgetType(EXPENSE);
        currentBudgetTwo.setEstimate(BigDecimal.valueOf(150.0));
        currentBudgetTwo.setStartDate(LocalDate.of(2023, 2, 1));
        currentBudgetTwo.setEndDate(LocalDate.of(2023, 2, 28));
        currentBudgetTwo.setCategory(categoryEntity2);

        currentBudgetTwoDto = new BudgetDto(currentBudgetTwo.getBudgetId(), currentBudgetTwo.getAuthor().getEmail(), currentBudgetTwo.getBudgetType(),
                currentBudgetTwo.getEstimate(), BigDecimal.valueOf(50), BigDecimal.valueOf(100), categoryDtoHouse, "", currentBudgetTwo.getStartDate(), currentBudgetTwo.getEndDate(), false);
    }

    @Test
    void testGeneratePieReportByStartAndEndDate() {
        List<BudgetDto> budgetDtos = List.of(currentBudgetDto, currentBudgetTwoDto);

        when(budgetService.search(EXPENSE, null, LocalDate.of(2023, 1, 1), LocalDate.of(2023, 1, 31)))
                .thenReturn(budgetDtos);

        List<ReportPieChartDto> result = reportService.generatePieReportByStartAndEndDate(
                EXPENSE,
                LocalDate.of(2023, 1, 1),
                LocalDate.of(2023, 1, 31)
        );

        assertEquals(2, result.size());
        assertEquals(BigDecimal.valueOf(90), result.get(0).totalForBudget());
        assertEquals(BigDecimal.valueOf(50), result.get(1).totalForBudget());
        assertEquals(BigDecimal.valueOf(64.2900).setScale(4), result.get(0).percent().setScale(4));
        assertEquals(BigDecimal.valueOf(35.7100).setScale(4), result.get(1).percent().setScale(4));
        assertEquals("Food", result.get(0).categoryName());
        assertEquals("House", result.get(1).categoryName());
    }


    @Test
    void testGenerateLineReportByBudgetId_ThrowsIfBudgetNotFound() {
        when(budgetService.getBudgetDtoById(1L)).thenReturn(null);

        ApplicationException ex = assertThrows(ApplicationException.class,
                () -> reportService.generateLineReportByBudgetId(1L));

        assertEquals("BUDGET_NOT_FOUND", ex.getMessage());
    }

    @Test
    void testGenerateLineReportByBudgetId_ReturnsReport() {
        TransactionDto transactionDto1 = new TransactionDto(1L, "user1@example.com", previousBudget.getBudgetId(), BigDecimal.ONE, "", LocalDateTime.now());
        TransactionDto transactionDto2 = new TransactionDto(2L, "user2@example.com", previousBudget.getBudgetId(), BigDecimal.TWO, "", LocalDateTime.now());

        when(budgetService.getBudgetDtoById(1L)).thenReturn(previousBudgetDto);
        when(transactionService.getTransactionsByBudgetIdSortedByCreatedAt(1L)).thenReturn(List.of(transactionDto1, transactionDto2));
        when(budgetService.getUserEmailsWithAccessRoleEditorByBudgetId(1L)).thenReturn(Set.of("user1@example.com", "user2@example.com"));

        List<ReportLineChartDto> report = reportService.generateLineReportByBudgetId(previousBudget.getBudgetId());
        assertEquals(1, report.size());
        assertEquals(BigDecimal.ONE, report.get(0).values().get("user1@example.com"));
        assertEquals(BigDecimal.TWO, report.get(0).values().get("user2@example.com"));
    }

    @Test
    void testGenerateDoubleBarReportByDates_WithPreviousData() {
        when(budgetService.search(EXPENSE, null, LocalDate.of(2023, 2, 1), LocalDate.of(2023, 2, 28)))
                .thenReturn(List.of(currentBudgetDto, currentBudgetTwoDto));
        when(budgetRepository.findBudgetWithEarliestStartDate())
                .thenReturn(Optional.of(
                        previousBudget
                ));
        when(budgetService.search(EXPENSE, null, LocalDate.of(2023, 1, 1), LocalDate.of(2023, 2, 1)))
                .thenReturn(List.of(previousBudgetDto));

        List<ReportDoubleBarChartDto> result = reportService.generateDoubleBarReportByDates(EXPENSE,
                LocalDate.of(2023, 2, 1), LocalDate.of(2023, 2, 28));

        assertEquals(2, result.size());
        assertEquals(BigDecimal.valueOf(0), result.get(0).pastBudgetsAverage());
        assertEquals(BigDecimal.valueOf(10), result.get(1).pastBudgetsAverage());
        assertEquals(BigDecimal.valueOf(50), result.get(0).currentBudgetsAverage());
        assertEquals(BigDecimal.valueOf(90), result.get(1).currentBudgetsAverage());
    }
}
