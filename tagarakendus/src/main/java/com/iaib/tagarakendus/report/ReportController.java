package com.iaib.tagarakendus.report;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/report")
@Slf4j
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/pie-chart/{budgetType}")
    public ResponseEntity<List<ReportPieChartDto>> generatePieChartReports(@PathVariable("budgetType") String budgetType,
                                                                           @RequestParam(value = "startDate", required = false) LocalDate startDate,
                                                                           @RequestParam(value = "endDate", required = false) LocalDate endDate) {
        log.info("Generating pie-chart reports - startDate: {}, endDate: {}", startDate, endDate);
        return new ResponseEntity<>(reportService.generatePieReportByStartAndEndDate(budgetType, startDate, endDate), HttpStatus.OK);

    }

    @GetMapping("/line-chart/{budgetId}")
    public ResponseEntity<List<ReportLineChartDto>> generateLineChartReports(@PathVariable("budgetId") Long budgetId) {
        log.info("Generating line chart reports - budgetId: {}", budgetId);
        return new ResponseEntity<>(reportService.generateLineReportByBudgetId(budgetId), HttpStatus.OK);
    }

    @GetMapping("/double-bar-chart/{budgetType}")
    public ResponseEntity<List<ReportDoubleBarChartDto>> generateDoubleBarChartReports(@PathVariable("budgetType") String budgetType,
                                                                                       @RequestParam(value = "startDate", required = false) LocalDate startDate,
                                                                                       @RequestParam(value = "endDate", required = false) LocalDate endDate) {
        log.info("Generating double bar chart reports - startDate: {}, endDate: {}", startDate, endDate);
        return new ResponseEntity<>(reportService.generateDoubleBarReportByDates(budgetType, startDate, endDate), HttpStatus.OK);
    }

}
