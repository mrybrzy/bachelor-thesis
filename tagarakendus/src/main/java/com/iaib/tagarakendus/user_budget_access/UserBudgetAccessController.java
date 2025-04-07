package com.iaib.tagarakendus.user_budget_access;


import com.iaib.tagarakendus.budget.BudgetDto;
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
public class UserBudgetAccessController {

    private final UserBudgetAccessService userBudgetAccessService;

    @PostMapping("/user-budget-access")
    public ResponseEntity<UserBudgetAccessDto> createUserBudgetAccess(@RequestBody UserBudgetAccessDto userBudgetAccessDto) {
        return new ResponseEntity<>(userBudgetAccessService.createUserBudgetAccess(userBudgetAccessDto), HttpStatus.CREATED);
    }

    @GetMapping("/user-budget-access/{budget_id}")
    public ResponseEntity<List<UserBudgetAccessDto>> getUsersWithBudgetAccessByBudgetId(@PathVariable("budget_id") Long budgetId) {
        return new ResponseEntity<>(userBudgetAccessService.getUsersWithAccessToBudget(budgetId), HttpStatus.OK);
    }

    @GetMapping("/user-budget-access/budgets/{userEmail}")
    public ResponseEntity<List<BudgetDto>> getBudgetsWithUserAccessByUserEmail(@PathVariable("userEmail") String userEmail) {
        return new ResponseEntity<>(userBudgetAccessService.getBudgetsWithUserAccessByUserEmail(userEmail), HttpStatus.OK);
    }
    @GetMapping("/user-budget-access/author/{userEmail}")
    public ResponseEntity<List<BudgetDto>> getAuthorBudgetsHavingAnyUserBudgetAccesses(@PathVariable("userEmail") String userEmail) {
        return new ResponseEntity<>(userBudgetAccessService.getAuthorBudgetsWithAnyAccesses(userEmail), HttpStatus.OK);
    }
}
