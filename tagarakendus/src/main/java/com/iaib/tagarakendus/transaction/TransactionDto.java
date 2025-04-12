package com.iaib.tagarakendus.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDto(
        Long transactionId,
        String userEmail,
        Long budgetId,
        BigDecimal amount,
        String description,
        LocalDateTime createdAt) {
}
