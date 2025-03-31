package com.iaib.tagarakendus.budget;

import com.iaib.tagarakendus.expense.ExpenseDto;
import com.iaib.tagarakendus.saving.SavingDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class BudgetController {
    private final BudgetService budgetService;

    @GetMapping("/budget/author/{author}")
    public ResponseEntity<List<BudgetDto>> getBudgetByAuthor(@PathVariable("author") String author) {
        return new ResponseEntity<>(budgetService.getBudgetByAuthor(author), HttpStatus.OK);
    }

    @PostMapping("/budget")
    public ResponseEntity<BudgetDto> createBudget(@RequestBody BudgetDto budgetDto) {
        return new ResponseEntity<>(budgetService.createBudget(budgetDto), HttpStatus.CREATED);
    }

    @GetMapping("/budget/total/expense/{budget_id}")
    public ResponseEntity<Map<ExpenseDto, BigDecimal>> getExpenseBudgetTotal(@PathVariable("budget_id") Long budgetId) {
        return new ResponseEntity<>(budgetService.getExpenseBudgetTotalAmount(budgetId), HttpStatus.OK);
    }

    @GetMapping("/budget/total/saving/{budget_id}")
    public ResponseEntity<Map<SavingDto, BigDecimal>> getSavingBudgetTotal(@PathVariable("budget_id") Long budgetId) {
        return new ResponseEntity<>(budgetService.getSavingBudgetTotalAmount(budgetId), HttpStatus.OK);
    }

    @GetMapping("/budget/{budget_id}")
    public ResponseEntity<BudgetDto> getBudgetById(@PathVariable("budget_id") Long budgetId) {
        return new ResponseEntity<>(budgetService.getBudgetById(budgetId), HttpStatus.OK);
    }
}
