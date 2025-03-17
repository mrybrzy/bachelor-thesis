package com.iaib.tagarakendus.expense;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ExpenseDto(
        Long expenseId,
        String userEmail,
        Long categoryId,
        Long budgetId,
        BigDecimal amount,
        LocalDateTime createdAt) {
}
