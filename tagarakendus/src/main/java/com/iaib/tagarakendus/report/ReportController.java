package com.iaib.tagarakendus.report;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.category.CategoryDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/report")
    public ResponseEntity<List<ReportDto>> generateReports(
            @RequestParam(value = "budgetType") String budgetType,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "startDate", required = false) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) LocalDate endDate
    ) {
        log.info("Generating reports with parameters - budgetType: {}, categoryId: {}, startDate: {}, endDate: {}",
                budgetType, categoryId, startDate, endDate);

        List<ReportDto> reports = reportService.generateReports(budgetType, categoryId, startDate, endDate);
        System.out.println("Generated reports: " + reports);
        return new ResponseEntity<>(reports, HttpStatus.CREATED);
    }

    @GetMapping("/report/pie-chart")
    public ResponseEntity<List<ReportPieChartDto>> generatePieChartReports(
            @RequestParam(value = "budgetType") String budgetType,
            @RequestParam(value = "startDate", required = false) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) LocalDate endDate) {
        log.info("Generating pie-chart reports - startDate: {}, endDate: {}", startDate, endDate);
    return new ResponseEntity<>(reportService.generatePieReportByStartAndEndDate(budgetType, startDate, endDate), HttpStatus.CREATED);

    }


}
