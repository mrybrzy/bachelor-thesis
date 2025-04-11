package com.iaib.tagarakendus.report;

import java.math.BigDecimal;
import java.util.Map;

public record
ReportLineChartDto(
        String date,
        Map<String, BigDecimal> values
) {
}
