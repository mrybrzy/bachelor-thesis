package com.iaib.tagarakendus.budget;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetDto(
        Long budgetId,
        String author,
        Long categoryId,
        BigDecimal estimate,
        String description,
        LocalDate startDate,
        LocalDate endDate
) {
}
