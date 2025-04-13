package com.iaib.tagarakendus.report;

import com.iaib.tagarakendus.category.CategoryDto;

import java.math.BigDecimal;

public record ReportDoubleBarChartDto(
        CategoryDto categoryDto,
        BigDecimal pastBudgetsAverage,
        BigDecimal currentBudgetsAverage
) {
}
