package com.iaib.tagarakendus.saving;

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
public class SavingController {

    private final SavingService savingService;

    @PostMapping("/saving")
    public ResponseEntity<SavingDto> createSaving(@RequestBody SavingDto SavingDto) {
        return new ResponseEntity<>(savingService.createSaving(SavingDto), HttpStatus.CREATED);
    }

    @GetMapping("/saving/{budget_id}")
    public ResponseEntity<List<SavingDto>> getSavingsByBudgetId(@PathVariable("budget_id") Long budgetId) {
        return new ResponseEntity<>(savingService.getSavingsByBudgetId(budgetId), HttpStatus.OK);
    }


}
