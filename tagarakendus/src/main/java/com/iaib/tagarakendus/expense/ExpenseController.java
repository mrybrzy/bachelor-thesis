package com.iaib.tagarakendus.expense;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping("/expense")
    public ResponseEntity<ExpenseDto> createExpense(@RequestBody ExpenseDto expenseDto) {
        log.info("Creating expense {}", expenseDto);
        return new ResponseEntity<>(expenseService.createExpense(expenseDto), HttpStatus.CREATED);
    }

    @GetMapping("/expense/{budget_id}")
    public ResponseEntity<List<ExpenseDto>> getExpensesByBudgetId(@PathVariable("budget_id") Long budgetId) {
        return new ResponseEntity<>(expenseService.getExpensesByBudgetId(budgetId), HttpStatus.OK);
    }


}
