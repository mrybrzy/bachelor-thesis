package com.iaib.tagarakendus.budget;

import com.iaib.tagarakendus.category.CategoryService;
import com.iaib.tagarakendus.expense.ExpenseDto;
import com.iaib.tagarakendus.expense.ExpenseService;
import com.iaib.tagarakendus.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final BudgetMapper budgetMapper;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ExpenseService expenseService;

    public List<BudgetDto> getBudgetByAuthor(String author) {
        return budgetMapper.toDtoList(budgetRepository.findByAuthor(author));
    }


    public BudgetDto createBudget(BudgetDto budgetDto) {
        if (!userService.checkIfUserExists(budgetDto.author())) {
            throw new RuntimeException("User does not exist.");
        }
        if (!categoryService.checkIfCategoryExists(budgetDto.categoryId())) {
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

    public BigDecimal getBudgetTotalAmount(Long budgetId) {
        List<ExpenseDto> allExpenses = expenseService.getExpensesByBudgetId(budgetId);
        return allExpenses.stream()
                .map(ExpenseDto::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BudgetDto getBudgetById(Long budgetId) {
        return budgetMapper.toDto(budgetRepository.findById(budgetId).orElse(null));
    }
}
