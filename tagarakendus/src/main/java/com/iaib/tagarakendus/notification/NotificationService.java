package com.iaib.tagarakendus.notification;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user_budget_access.UserBudgetAccessDto;
import com.iaib.tagarakendus.user_budget_access.UserBudgetAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UserBudgetAccessService userBudgetAccessService;

    public void createNotification(UserDto actionUser, BudgetDto budgetDto, String message) {
        List<UserBudgetAccessDto> accesses = userBudgetAccessService.getUsersWithAccessToBudget(budgetDto.budgetId());





    }
}
