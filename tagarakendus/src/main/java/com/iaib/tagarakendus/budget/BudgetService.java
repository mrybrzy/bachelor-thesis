package com.iaib.tagarakendus.budget;

import com.iaib.tagarakendus.category.CategoryService;
import com.iaib.tagarakendus.expense.ExpenseDto;
import com.iaib.tagarakendus.expense.ExpenseMapper;
import com.iaib.tagarakendus.expense.ExpenseRepository;
import com.iaib.tagarakendus.saving.SavingDto;
import com.iaib.tagarakendus.saving.SavingMapper;
import com.iaib.tagarakendus.saving.SavingRepository;
import com.iaib.tagarakendus.user.UserService;
import com.iaib.tagarakendus.user_budget_access.UserBudgetAccessRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetService {
    private static final String EXPENSE = "expense";
    private static final String SAVING = "saving";
    private final BudgetRepository budgetRepository;
    private final BudgetMapper budgetMapper;
    private final UserService userService;
    private final CategoryService categoryService;
    private final UserBudgetAccessRepository userBudgetAccessRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;
    private final SavingMapper savingMapper;
    private final SavingRepository savingRepository;


    public List<BudgetDto> getBudgetByAuthorAndTypeExpense(String author) {
        List<BudgetEntity> budgetEntityList = budgetRepository.findByAuthorAndBudgetType(author, EXPENSE);
        return calculateBudgetEntity(budgetEntityList);
    }


    public List<BudgetDto> getBudgetByAuthorAndTypeSaving(String author) {
        List<BudgetEntity> budgetEntityList = budgetRepository.findByAuthorAndBudgetType(author, SAVING);
        return calculateBudgetEntity(budgetEntityList);
    }

    public List<BudgetDto> calculateBudgetEntity(List<BudgetEntity> budgetEntityList) {
        for (BudgetEntity budgetEntity : budgetEntityList) {
            budgetEntity.setTotal(calculateBudgetTotal(budgetEntity));
            BigDecimal variance = budgetEntity.getEstimate().subtract(budgetEntity.getTotal());
            budgetEntity.setVariance(variance);
            budgetEntity.setShared(userBudgetAccessRepository.existsByBudgetId(budgetEntity.getBudgetId()));
        }
        return budgetMapper.toDtoList(budgetEntityList);
    }

    public boolean checkUserCanMakeChanges(String userEmail, Long budgetId) {
        return budgetRepository.findById(budgetId)
                .map(budget -> budget.getAuthor().equals(userEmail) ||
                        userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndUserEmail(budgetId, userEmail)
                                .map(access -> "editor".equals(access.getRole()))
                                .orElse(false))
                .orElse(false);
    }

    public BudgetDto createBudget(BudgetDto budgetDto) {
        if (!userService.checkIfUserExists(budgetDto.author())) {
            throw new RuntimeException("User does not exist.");
        }
        if (!categoryService.checkIfCategoryExists(budgetDto.category().categoryId())) {
            throw new RuntimeException("Category does not exist.");
        }

        if (budgetDto.startDate().isAfter(budgetDto.endDate())) {
            throw new RuntimeException("Start date cannot be after end date.");
        }

        if (budgetDto.estimate().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Estimate cannot be negative.");
        }
        BudgetEntity budgetEntity = budgetMapper.toEntity(budgetDto);
        budgetEntity = budgetRepository.save(budgetEntity);
        return budgetMapper.toDto(budgetEntity);
    }

    public BigDecimal getExpenseBudgetTotalAmount(Long budgetId) {
        List<ExpenseDto> allExpenses = expenseMapper.toDtoList(expenseRepository.findByBudgetId(budgetId));
        return allExpenses.stream()
                .map(ExpenseDto::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    public BudgetDto getBudgetById(Long budgetId) {
        return budgetMapper.toDto(budgetRepository.findById(budgetId).orElse(null));
    }

    public BigDecimal getSavingBudgetTotalAmount(Long budgetId) {
        List<SavingDto> allSavings = savingMapper.toDtoList(savingRepository.findByBudgetId(budgetId));
        return allSavings.stream()
                .map(SavingDto::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateBudgetTotal(BudgetEntity budgetEntity) {
        if (budgetEntity.getBudgetType().equals(EXPENSE)) {
            return getExpenseBudgetTotalAmount(budgetEntity.getBudgetId());
        }
        return getSavingBudgetTotalAmount(budgetEntity.getBudgetId());
    }


    public List<BudgetDto> search(String budgetType, Long categoryId, LocalDate startDate, LocalDate endDate) {
        String user = userService.getAuthenticatedUserEmail();
        if ((categoryId == null) && ((startDate == null) && (endDate == null))) {
            if (budgetType.equalsIgnoreCase(EXPENSE)) {
                return getBudgetByAuthorAndTypeExpense(user);
            }
            return getBudgetByAuthorAndTypeSaving(user);
        }

        if (startDate != null && endDate == null) {
            endDate = LocalDate.now();
        } else if (endDate != null && startDate == null) {
            startDate = LocalDate.now().minusYears(1);
        }
        Sort sort = Sort.by(Sort.Order.asc("startDate"));

        if (categoryId != null) {
            return calculateBudgetEntity(budgetRepository.findBudgetEntitiesByAuthorAndCategory_CategoryIdAndStartDateGreaterThanEqualAndEndDateLessThanEqualAndBudgetType(
                    user, categoryId, startDate, endDate, budgetType, sort
            ));
        }
        return calculateBudgetEntity(budgetRepository.findBudgetEntitiesByAuthorAndStartDateGreaterThanEqualAndEndDateLessThanEqualAndBudgetType(user, startDate, endDate, budgetType, sort));


    }

    public List<BudgetDto> searchWithAccess(String budgetType, Long categoryId, LocalDate startDate, LocalDate endDate) {
        //todo
        return null;

    }
}
