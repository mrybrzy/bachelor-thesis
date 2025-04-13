package com.iaib.tagarakendus.report;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.category.CategoryDto;
import com.iaib.tagarakendus.transaction.TransactionDto;
import com.iaib.tagarakendus.transaction.TransactionService;
import com.iaib.tagarakendus.user_budget_access.UserBudgetAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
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
    private final BudgetRepository budgetRepository;

    public List<ReportPieChartDto> generatePieReportByStartAndEndDate(String budgetType, LocalDate startDate, LocalDate endDate) {
        List<BudgetDto> budgetDtos = budgetService.search(budgetType, null, startDate, endDate);

        Map<CategoryDto, BigDecimal> groupedByCategory = budgetDtos.stream()
                .collect(Collectors.groupingBy(
                        BudgetDto::category,
                        Collectors.mapping(BudgetDto::total, Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
                ));

        BigDecimal totalAmount = groupedByCategory.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return List.of();
        }

        return groupedByCategory.entrySet().stream()
                .map(entry -> {
                    CategoryDto category = entry.getKey();
                    BigDecimal totalForCategory = entry.getValue();
                    BigDecimal percentage = totalForCategory
                            .divide(totalAmount, 4, BigDecimal.ROUND_HALF_UP)
                            .multiply(BigDecimal.valueOf(100));
                    return new ReportPieChartDto(
                            category.name(),
                            percentage,
                            category.color(),
                            category.emojiUnicodeRepresentation(),
                            totalForCategory,
                            totalAmount
                    );
                })
                .sorted(Comparator.comparing(ReportPieChartDto::totalForBudget).reversed())
                .collect(Collectors.toList());
    }


    public List<ReportLineChartDto> generateLineReportByBudgetId(Long budgetId) {
        BudgetDto budgetDto = budgetService.getBudgetById(budgetId);
        if (budgetDto == null) {
            throw new RuntimeException("Budget not found");
        }

        return generateTransactionReport(budgetId, budgetDto);
    }

    private List<ReportLineChartDto> generateTransactionReport(Long budgetId, BudgetDto budgetDto) {
        List<TransactionDto> transactionDtos = transactionService.getTransactionsByBudgetIdSortedByCreatedAt(budgetId);

        LocalDate startDate = budgetDto.startDate();
        LocalDate endDate = budgetDto.endDate().isBefore(LocalDate.now())
                ? budgetDto.endDate()
                : LocalDate.now();

        Map<LocalDate, Map<String, BigDecimal>> groupedExpenses = new TreeMap<>();
        Set<String> uniqueUserEmails = new HashSet<>();

        for (TransactionDto transactionDto : transactionDtos) {
            LocalDate date = transactionDto.createdAt().toLocalDate();
            String email = transactionDto.userEmail();
            uniqueUserEmails.add(email);

            groupedExpenses.putIfAbsent(date, new HashMap<>());
            groupedExpenses.get(date).merge(email, transactionDto.amount(), BigDecimal::add);
        }

        List<String> orderedUsers = new ArrayList<>();
        if (budgetDto.authorEmail() != null) {
            orderedUsers.add(budgetDto.authorEmail());
        }
        uniqueUserEmails.remove(budgetDto.authorEmail());
        orderedUsers.addAll(uniqueUserEmails);

        return buildCompleteReport(startDate, endDate, groupedExpenses, orderedUsers);
    }

    private List<ReportLineChartDto> buildCompleteReport(LocalDate startDate, LocalDate endDate,
                                                         Map<LocalDate, Map<String, BigDecimal>> groupedExpenses,
                                                         List<String> orderedUsers) {
        List<ReportLineChartDto> reportDtos = new ArrayList<>();

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            Map<String, BigDecimal> values = groupedExpenses.getOrDefault(date, new HashMap<>());

            ReportLineChartDto dto = new ReportLineChartDto(date.toString(), new HashMap<>());
            for (String user : orderedUsers) {
                dto.values().put(user, values.getOrDefault(user, BigDecimal.ZERO));
            }

            reportDtos.add(dto);
        }

        return reportDtos;
    }


    public List<ReportDoubleBarChartDto> generateDoubleBarReportByDates(String budgetType, LocalDate startDate, LocalDate endDate) {
        List<BudgetDto> currentBudgets = budgetService.search(budgetType, null, startDate, endDate);
        List<BudgetCategoryAverage> currentAverages = calculateBudgetIdsByCategory(currentBudgets);

        Optional<BudgetEntity> earliestBudgetByStartDate = budgetRepository.findBudgetWithEarliestStartDate();

        if (earliestBudgetByStartDate.isPresent()) {
            List<BudgetDto> previousBudgetsByCategory = budgetService.search(
                    budgetType, null,
                    earliestBudgetByStartDate.get().getStartDate(), startDate);

            List<BudgetCategoryAverage> previousAverages = calculateBudgetIdsByCategory(previousBudgetsByCategory);
            Map<CategoryDto, BigDecimal> previousAveragesMap = previousAverages.stream()
                    .collect(Collectors.toMap(BudgetCategoryAverage::category, BudgetCategoryAverage::total));

            return currentAverages.stream()
                    .map(currentCategory -> {
                        BigDecimal currentAvg = currentCategory.total();
                        CategoryDto category = currentCategory.category();
                        BigDecimal pastAvg = previousAveragesMap.getOrDefault(category, BigDecimal.ZERO);

                        return new ReportDoubleBarChartDto(
                                category,
                                pastAvg,
                                currentAvg
                        );
                    })
                    .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }


    public List<BudgetCategoryAverage> calculateBudgetIdsByCategory(List<BudgetDto> currentBudgets) {
        return currentBudgets.stream()
                .collect(Collectors.groupingBy(
                        BudgetDto::category,
                        Collectors.mapping(
                                b -> b,
                                Collectors.toList()))
                )
                .entrySet().stream()
                .map(entry -> {
                    CategoryDto category = entry.getKey();
                    List<BudgetDto> budgets = entry.getValue();

                    BigDecimal sum = budgets.stream()
                            .map(BudgetDto::total)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal averageTotal = budgets.isEmpty() ? BigDecimal.ZERO : sum.divide(BigDecimal.valueOf(budgets.size()), BigDecimal.ROUND_HALF_UP);

                    List<Long> budgetIds = budgets.stream()
                            .map(BudgetDto::budgetId)
                            .collect(Collectors.toList());

                    return new BudgetCategoryAverage(category, averageTotal, budgetIds);
                })
                .collect(Collectors.toList());
    }

    private record BudgetCategoryAverage(CategoryDto category, BigDecimal total, List<Long> budgetId) {
    }
}

