package com.iaib.tagarakendus.budget;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class BudgetController {
    private final BudgetService budgetService;

    @GetMapping("/budget/{author}")
    public List<BudgetDto> getBudgetByAuthor(@PathVariable("author") String author) {
        return budgetService.getBudgetByAuthor(author);
    }

    @PostMapping("/budget")
    public void createBudget(@RequestBody BudgetDto budgetDto) {
        budgetService.createBudget(budgetDto);
    }
}
