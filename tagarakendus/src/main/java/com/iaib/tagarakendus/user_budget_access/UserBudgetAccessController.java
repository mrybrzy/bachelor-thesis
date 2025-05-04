package com.iaib.tagarakendus.user_budget_access;


import com.iaib.tagarakendus.budget.BudgetDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
public class UserBudgetAccessController {

    private final UserBudgetAccessService userBudgetAccessService;

    @PostMapping("/user-budget-access")
    public ResponseEntity<UserBudgetAccessDto> createUserBudgetAccess(@RequestBody UserBudgetAccessDto userBudgetAccessDto) {
        return new ResponseEntity<>(userBudgetAccessService.createUserBudgetAccess(userBudgetAccessDto), HttpStatus.CREATED);
    }

    @GetMapping("/user-budget-access/users/{budgetId}")
    public ResponseEntity<List<UserBudgetAccessDto>> getUsersWithBudgetAccessByBudgetId(@PathVariable("budgetId") Long budgetId) {
        return new ResponseEntity<>(userBudgetAccessService.getAccessDtosByBudgetId(budgetId), HttpStatus.OK);
    }

    @GetMapping("/search/user-budget-access")
    public ResponseEntity<List<BudgetDto>> searchBudgetsWithAccess(
            @RequestParam(value = "budgetType") String budgetType,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "startDate", required = false) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) LocalDate endDate
    ) {
        return new ResponseEntity<>(userBudgetAccessService.searchWithAccess(budgetType, categoryId, startDate, endDate), HttpStatus.OK);
    }

    @DeleteMapping("/user-budget-access/{userBudgetAccessId}")
    public ResponseEntity<Void> deleteUserBudgetAccess(@PathVariable("userBudgetAccessId") Long userBudgetAccessId) {
        boolean isDeleted = userBudgetAccessService.deleteUserBudgetAccess(userBudgetAccessId);
        if (isDeleted) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.METHOD_NOT_ALLOWED);
    }
}
