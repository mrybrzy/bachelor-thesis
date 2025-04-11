package com.iaib.tagarakendus.report;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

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

    @GetMapping("/report/line-chart/{budget-id}/{budget-type}")
    public ResponseEntity<List<ReportLineChartDto>> generateLineChartReports(@PathVariable("budget-id") Long budgetId, @PathVariable("budget-type") String budgetType) {
        log.info("Generating line chart reports - budgetId: {}", budgetId);
        return new ResponseEntity<>(reportService.generateLineReportByBudgetId(budgetId, budgetType), HttpStatus.OK);
    }


}
