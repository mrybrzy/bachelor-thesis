package com.iaib.tagarakendus.budget;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class BudgetController {
    private final BudgetService budgetService;

    @PostMapping("/budget")
    public ResponseEntity<BudgetDto> createBudget(@RequestBody BudgetDto budgetDto) {
        return new ResponseEntity<>(budgetService.createBudget(budgetDto), HttpStatus.CREATED);
    }

    @GetMapping("/budget/{budgetId}")
    public ResponseEntity<BudgetDto> getBudgetById(@PathVariable("budgetId") Long budgetId) {
        return new ResponseEntity<>(budgetService.getBudgetDtoById(budgetId), HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<BudgetDto>> searchBudgets(
            @RequestParam(value = "budgetType") String budgetType,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "startDate", required = false) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) LocalDate endDate
    ) {
        return new ResponseEntity<>(budgetService.search(budgetType, categoryId, startDate, endDate), HttpStatus.OK);
    }
}
