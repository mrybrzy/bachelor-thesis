package com.iaib.tagarakendus.expense;

import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;
    private final UserRepository userRepository;
    private final BudgetRepository budgetRepository;

    public ExpenseDto createExpense(ExpenseDto expenseDto) {
        if (!userRepository.findByEmail(expenseDto.userEmail()).isPresent()) {
            throw new IllegalArgumentException("No such user");
        }
        if (!budgetRepository.findById(expenseDto.budgetId()).isPresent()) {
            throw new IllegalArgumentException("No such budget");
        }
        if (!(expenseDto.amount().compareTo(BigDecimal.ZERO) > 0)) {
            throw new IllegalArgumentException("Invalid amount");
        }
        ExpenseEntity expenseEntity = expenseMapper.toEntity(expenseDto);
        expenseEntity = expenseRepository.save(expenseEntity);
        return expenseMapper.toDto(expenseEntity);
    }

    public List<ExpenseDto> getExpensesByBudgetId(Long budgetId) {
        return expenseMapper.toDtoList(expenseRepository.findByBudgetId(budgetId));
    }
}
