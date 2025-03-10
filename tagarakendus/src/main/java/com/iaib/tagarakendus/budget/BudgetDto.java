package com.iaib.tagarakendus.budget;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetDto(
        Long budgetId,
        String name,
        String author,
        Long categoryId,
        BigDecimal estimate,
        LocalDate startDate,
        LocalDate endDate
) {
}
