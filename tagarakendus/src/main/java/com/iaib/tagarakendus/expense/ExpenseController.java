package com.iaib.tagarakendus.expense;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping("/expense")
    public void createExpense(@RequestBody ExpenseDto expenseDto) {
        expenseService.createExpense(expenseDto);
    }

    @GetMapping("/expense/{budget_id}")
    public List<ExpenseDto> getExpensesByBudgetId(@PathVariable("budget_id") Long budgetId) {
        return expenseService.getExpensesByBudgetId(budgetId);
    }


}
