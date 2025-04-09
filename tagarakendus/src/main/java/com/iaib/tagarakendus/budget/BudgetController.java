package com.iaib.tagarakendus.budget;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class BudgetController {
    private final BudgetService budgetService;

    @GetMapping("/budget/expense/author/{author}")
    public ResponseEntity<List<BudgetDto>> getExpenseBudgetByAuthor(@PathVariable("author") String author) {
        return new ResponseEntity<>(budgetService.getBudgetByAuthorAndTypeExpense(author), HttpStatus.OK);
    }

    @GetMapping("/budget/saving/author/{author}")
    public ResponseEntity<List<BudgetDto>> getBSavingBudgetByAuthor(@PathVariable("author") String author) {
        return new ResponseEntity<>(budgetService.getBudgetByAuthorAndTypeSaving(author), HttpStatus.OK);
    }

    @PostMapping("/budget")
    public ResponseEntity<BudgetDto> createBudget(@RequestBody BudgetDto budgetDto) {
        return new ResponseEntity<>(budgetService.createBudget(budgetDto), HttpStatus.CREATED);
    }

    @GetMapping("/budget/{budget_id}")
    public ResponseEntity<BudgetDto> getBudgetById(@PathVariable("budget_id") Long budgetId) {
        return new ResponseEntity<>(budgetService.getBudgetById(budgetId), HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<BudgetDto>> searchBudgets(
            @RequestParam(value = "budgetType") String budgetType,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "startDate", required = false) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) LocalDate endDate
    ) {
        return new ResponseEntity<>(budgetService.search(budgetType, categoryId, startDate, endDate), HttpStatus.CREATED);
    }

    @GetMapping("/search/user-budget-access")
    public ResponseEntity<List<BudgetDto>> searchBudgetsWithAccess(
            @RequestParam(value = "budgetType") String budgetType,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "startDate", required = false) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) LocalDate endDate
    ) {
        return new ResponseEntity<>(budgetService.searchWithAccess(budgetType, categoryId, startDate, endDate), HttpStatus.CREATED);
    }
}
