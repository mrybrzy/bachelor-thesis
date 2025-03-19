package com.iaib.tagarakendus.budget;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    public List<BudgetDto> getBudgetByAuthor(@PathVariable("author") String author) {
        return budgetService.getBudgetByAuthor(author);
    }

    @PostMapping("/budget")
    public void createBudget(@RequestBody BudgetDto budgetDto) {
        budgetService.createBudget(budgetDto);
    }

    @GetMapping("/budget/total/{budget_id}")
    public BigDecimal getBudgetTotal(@PathVariable("budget_id") Long budgetId) {
        return budgetService.getBudgetTotalAmount(budgetId);
    }

    @GetMapping("/budget/{budget_id}")
    public BudgetDto getBudgetById(@PathVariable("budget_id") Long budgetId) {
        return budgetService.getBudgetById(budgetId);
    }
}
