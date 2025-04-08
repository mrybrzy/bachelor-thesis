package com.iaib.tagarakendus.user_budget_access;

public record UserBudgetAccessDto(
        Long userBudgetAccessId,
        Long budgetId,
        String userEmail,
        String role
) {
}
