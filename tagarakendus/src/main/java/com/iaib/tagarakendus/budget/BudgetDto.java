package com.iaib.tagarakendus.budget;

import com.iaib.tagarakendus.category.CategoryDto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetDto(
        Long budgetId,
        String authorEmail,
        String budgetType,
        BigDecimal estimate,
        BigDecimal total,
        BigDecimal variance,
        CategoryDto category,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        Boolean shared
) {
}
