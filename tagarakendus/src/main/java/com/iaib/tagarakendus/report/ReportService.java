package com.iaib.tagarakendus.report;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.transaction.TransactionDto;
import com.iaib.tagarakendus.transaction.TransactionService;
import com.iaib.tagarakendus.user_budget_access.UserBudgetAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {
    private final BudgetService budgetService;
    private final TransactionService transactionService;
    private final UserBudgetAccessService userBudgetAccessService;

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
                .sorted(Comparator.comparing(ReportPieChartDto::totalForBudget).reversed())
                .collect(Collectors.toList());

    }

    public List<ReportLineChartDto> generateLineReportByBudgetId(Long budgetId, String budgetType) {
        BudgetDto budgetDto = budgetService.getBudgetById(budgetId);
        if (budgetDto == null) {
            throw new RuntimeException("Budget not found");
        }

        List<ReportLineChartDto> reportDtos = new ArrayList<>();
        List<String> editorEmails = userBudgetAccessService.getEditorEmailsByBudgetId(budgetId);

        if (budgetType.equalsIgnoreCase(budgetDto.budgetType())) {
            return generateTransactionReport(budgetId, budgetDto, editorEmails);
        }
        return reportDtos;
    }

    private List<ReportLineChartDto> generateTransactionReport(Long budgetId, BudgetDto budgetDto, List<String> editorEmails) {
        List<TransactionDto> transactionDtos = transactionService.getTransactionsByBudgetIdSortedByCreatedAt(budgetId);

        Map<LocalDate, Map<String, BigDecimal>> groupedExpenses = new TreeMap<>();

        for (TransactionDto transactionDto : transactionDtos) {
            LocalDate date = transactionDto.createdAt().toLocalDate();
            String email = transactionDto.userEmail();

            groupedExpenses.putIfAbsent(date, new HashMap<>());
            groupedExpenses.get(date).put(email,
                    groupedExpenses.get(date).getOrDefault(email, BigDecimal.ZERO).add(transactionDto.amount()));
        }

        List<String> orderedUsers = collectUserEmails(budgetDto, editorEmails);

        return convertGroupedTransactionsToReport(groupedExpenses, orderedUsers);
    }

    private List<String> collectUserEmails(BudgetDto budgetDto, List<String> editorEmails) {
        String authorEmail = budgetDto.authorEmail();

        List<String> orderedUsers = new ArrayList<>();
        if (authorEmail != null) {
            orderedUsers.add(authorEmail);
        }
        orderedUsers.addAll(editorEmails);
        return orderedUsers;
    }


    private List<ReportLineChartDto> convertGroupedTransactionsToReport(Map<LocalDate, Map<String, BigDecimal>> groupedTransactions, List<String> orderedUsers) {
        List<ReportLineChartDto> reportDtos = new ArrayList<>();

        for (Map.Entry<LocalDate, Map<String, BigDecimal>> entry : groupedTransactions.entrySet()) {
            LocalDate date = entry.getKey();
            Map<String, BigDecimal> values = entry.getValue();

            ReportLineChartDto dto = new ReportLineChartDto(date.toString(), new HashMap<>());

            for (String user : orderedUsers) {
                BigDecimal amount = values.getOrDefault(user, BigDecimal.ZERO);
                dto.values().put(user, amount);
            }

            reportDtos.add(dto);
        }
        addMissingUsersWithZeroValues(groupedTransactions, orderedUsers);

        return reportDtos;
    }

    private void addMissingUsersWithZeroValues(Map<LocalDate, Map<String, BigDecimal>> groupedTransactions, List<String> orderedUsers) {
        for (Map.Entry<LocalDate, Map<String, BigDecimal>> entry : groupedTransactions.entrySet()) {
            Map<String, BigDecimal> values = entry.getValue();

            for (String user : orderedUsers) {
                values.putIfAbsent(user, BigDecimal.ZERO);
            }
        }
    }


}

