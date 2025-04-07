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

    @GetMapping("/user-budget-access/users/{budget_id}")
    public ResponseEntity<List<UserBudgetAccessDto>> getUsersWithBudgetAccessByBudgetId(@PathVariable("budget_id") Long budgetId) {
        return new ResponseEntity<>(userBudgetAccessService.getUsersWithAccessToBudget(budgetId), HttpStatus.OK);
    }

    @GetMapping("/user-budget-access/expense/{userEmail}")
    public ResponseEntity<List<BudgetDto>> getExpenseBudgetsWithUserAccessByUserEmail(@PathVariable("userEmail") String userEmail) {
        return new ResponseEntity<>(userBudgetAccessService.getBudgetsWithUserAccessByUserEmailAndTypeExpense(userEmail), HttpStatus.OK);
    }

    @GetMapping("/user-budget-access/saving/{userEmail}")
    public ResponseEntity<List<BudgetDto>> getSavingBudgetsWithUserAccessByUserEmail(@PathVariable("userEmail") String userEmail) {
        return new ResponseEntity<>(userBudgetAccessService.getBudgetsWithUserAccessByUserEmailAndTypeSaving(userEmail), HttpStatus.OK);
    }

    @DeleteMapping("/user-budget-access/{userBudgetAccessId}")
    public ResponseEntity<Void> deleteUserBudgetAccess(@PathVariable("userBudgetAccessId") Long userBudgetAccessId) {
        boolean isDeleted = userBudgetAccessService.deleteUserBudgetAccess(userBudgetAccessId);
        if (isDeleted) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
