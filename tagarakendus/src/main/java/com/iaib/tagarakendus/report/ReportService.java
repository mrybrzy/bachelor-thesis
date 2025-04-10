package com.iaib.tagarakendus.report;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.budget.BudgetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {
    private final BudgetService budgetService;

    public List<ReportDto> generateReports(String budgetType, Long categoryId, LocalDate startDate, LocalDate endDate) {
        System.out.println(budgetType + " " + categoryId + " " + startDate + " " + endDate);
        List<BudgetDto> budgetDtos = budgetService.search(budgetType, categoryId, startDate, endDate);
        final BigDecimal hundred = BigDecimal.valueOf(100);

        System.out.println(budgetDtos);
        return budgetDtos.stream()
                .map(budgetDto -> {
                    BigDecimal spentPercent = budgetDto.total()
                            .multiply(hundred)
                            .divide(budgetDto.estimate(), 2, RoundingMode.HALF_UP);

                    return new ReportDto(
                            spentPercent,
                            budgetDto.total(),
                            hundred.subtract(spentPercent),
                            budgetDto.variance()
                    );
                })
                .collect(Collectors.toList());
    }


    public List<ReportPieChartDto> generatePieReportByStartAndEndDate(String budgetType, LocalDate startDate, LocalDate endDate) {
        List<BudgetDto> budgetDtos = budgetService.search(budgetType, null, startDate, endDate);
        BigDecimal totalAmount = budgetDtos.stream()
                .map(BudgetDto::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return List.of();
        }
        return budgetDtos.stream()
                .map(budget -> {
                    BigDecimal percentage = budget.total()
                            .divide(totalAmount, 4, BigDecimal.ROUND_HALF_UP)
                            .multiply(BigDecimal.valueOf(100));
                    return new ReportPieChartDto(
                            budget.category().name(),
                            percentage,
                            budget.category().color(),
                            budget.category().emojiUnicodeRepresentation(),
                            budget.total(),
                            totalAmount
                    );
                })
                .sorted(Comparator.comparing(ReportPieChartDto::totalForBudget).reversed()) // Sort in descending order
                .collect(Collectors.toList());

    }
}

