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


    public void createBudget(BudgetDto budgetDto) {
        if (!userService.checkIfUserExists(budgetDto.author())) {
            throw new RuntimeException("User does not exist."); //todo add exception that user doesn't exist
        }
        if (!categoryService.checkIfCategoryExists(budgetDto.categoryId())) {
            throw new RuntimeException("Category does not exist."); //todo add exception that category doesn't exist
        }

        if (budgetDto.startDate().isAfter(budgetDto.endDate())) {
            throw new RuntimeException("Start date cannot be after end date."); // todo exception start and enddate are not valid
        }

        if (budgetDto.estimate().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Estimate cannot be negative."); // todo estimate not valid
        }
        budgetRepository.save(budgetMapper.toEntity(budgetDto));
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
