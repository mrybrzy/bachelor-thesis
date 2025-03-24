package com.iaib.tagarakendus.budget;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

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

    @GetMapping("/budget/total/{budget_id}")
    public ResponseEntity<BigDecimal> getBudgetTotal(@PathVariable("budget_id") Long budgetId) {
        return new ResponseEntity<>(budgetService.getBudgetTotalAmount(budgetId), HttpStatus.OK);
    }

    @GetMapping("/budget/{budget_id}")
    public ResponseEntity<BudgetDto> getBudgetById(@PathVariable("budget_id") Long budgetId) {
        return new ResponseEntity<>(budgetService.getBudgetById(budgetId), HttpStatus.OK);
    }
}
