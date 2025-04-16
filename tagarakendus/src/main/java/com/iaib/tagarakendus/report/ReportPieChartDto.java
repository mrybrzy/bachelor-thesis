package com.iaib.tagarakendus.report;

import java.math.BigDecimal;

public record ReportPieChartDto(
        Long categoryId,
        String categoryName,
        BigDecimal percent,
        String color,
        String emojiUnicodeRepresentation,
        BigDecimal totalForBudget,
        BigDecimal total
) {
}
