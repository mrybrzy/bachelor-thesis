package com.iaib.tagarakendus.report;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/report/pie-chart/{budget-type}/{start-date}/{end-date}")
    public ResponseEntity<List<ReportPieChartDto>> generatePieChartReports(@PathVariable("budget-type") String budgetType,
                                                                           @PathVariable("start-date") LocalDate startDate,
                                                                           @PathVariable("end-date") LocalDate endDate) {
        log.info("Generating pie-chart reports - startDate: {}, endDate: {}", startDate, endDate);
        return new ResponseEntity<>(reportService.generatePieReportByStartAndEndDate(budgetType, startDate, endDate), HttpStatus.OK);

    }

    @GetMapping("/report/line-chart/{budget-id}")
    public ResponseEntity<List<ReportLineChartDto>> generateLineChartReports(@PathVariable("budget-id") Long budgetId) {
        log.info("Generating line chart reports - budgetId: {}", budgetId);
        return new ResponseEntity<>(reportService.generateLineReportByBudgetId(budgetId), HttpStatus.OK);
    }

    @GetMapping("/report/double-bar-chart/{budget-type}/{start-date}/{end-date}")
    public ResponseEntity<List<ReportDoubleBarChartDto>> generateDoubleBarChartReports(@PathVariable("budget-type") String budgetType,
                                                                                       @PathVariable("start-date") LocalDate startDate,
                                                                                       @PathVariable("end-date") LocalDate endDate) {
        log.info("Generating double bar chart reports - startDate: {}, endDate: {}", startDate, endDate);
        return new ResponseEntity<>(reportService.generateDoubleBarReportByDates(budgetType, startDate, endDate), HttpStatus.OK);
    }

}
