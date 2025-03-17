package com.iaib.tagarakendus.expense;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;

    public void createExpense(ExpenseDto expenseDto) {
        //todo checking values
        expenseRepository.save(expenseMapper.toEntity(expenseDto));
    }

    public List<ExpenseDto> getExpensesByBudgetId(Long budgetId) {
        return expenseMapper.toDtoList(expenseRepository.findByBudgetId(budgetId));
    }
}
