package com.iaib.tagarakendus.report;

import java.math.BigDecimal;

public record ReportDto(
        BigDecimal spentPercent,
        BigDecimal spentAmount,
        BigDecimal remainingPercent,
        BigDecimal remainingAmount
) {
}

