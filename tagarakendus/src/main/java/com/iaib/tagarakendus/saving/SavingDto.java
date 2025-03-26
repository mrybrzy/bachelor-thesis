package com.iaib.tagarakendus.saving;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SavingDto(
        Long savingId,
        String userEmail,
        Long budgetId,
        BigDecimal amount,
        String description,
        LocalDateTime createdAt) {
}
