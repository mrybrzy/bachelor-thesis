package com.iaib.tagarakendus.report;

import java.math.BigDecimal;

public record ReportPieChartDto(
        Long categoryId,
        BigDecimal percent,
        String color,
        String emojiUnicodeRepresentation,
        BigDecimal totalForBudget,
        BigDecimal total
) {
}
