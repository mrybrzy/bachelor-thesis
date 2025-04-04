package com.iaib.tagarakendus.user_budget_access;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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


}
