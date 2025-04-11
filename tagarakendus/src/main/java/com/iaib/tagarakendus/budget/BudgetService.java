package com.iaib.tagarakendus.budget;

import com.iaib.tagarakendus.category.CategoryService;
import com.iaib.tagarakendus.transaction.TransactionDto;
import com.iaib.tagarakendus.transaction.TransactionMapper;
import com.iaib.tagarakendus.transaction.TransactionRepository;
import com.iaib.tagarakendus.user.UserService;
import com.iaib.tagarakendus.user_budget_access.UserBudgetAccessRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetService {
    private final BudgetRepositoryCustom budgetRepositoryCustom;
    private final BudgetRepository budgetRepository;
    private final BudgetMapper budgetMapper;
    private final UserService userService;
    private final CategoryService categoryService;
    private final UserBudgetAccessRepository userBudgetAccessRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    public List<BudgetDto> calculateBudgetEntity(List<BudgetEntity> budgetEntityList) {
        for (BudgetEntity budgetEntity : budgetEntityList) {
            budgetEntity.setTotal(calculateBudgetTotal(budgetEntity));
            BigDecimal variance = budgetEntity.getEstimate().subtract(budgetEntity.getTotal());
            budgetEntity.setVariance(variance);
            budgetEntity.setShared(userBudgetAccessRepository.existsByBudgetId(budgetEntity.getBudgetId()));
        }
        return budgetMapper.toDtoList(budgetEntityList);
    }

    public boolean checkUserCanMakeChanges(String userEmail, Long budgetId) {
        return budgetRepository.findById(budgetId)
                .map(budget -> budget.getAuthor().equals(userEmail) ||
                        userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndUserEmail(budgetId, userEmail)
                                .map(access -> "editor".equals(access.getRole()))
                                .orElse(false))
                .orElse(false);
    }

    public BudgetDto createBudget(BudgetDto budgetDto) {
        if (!userService.checkIfUserExists(budgetDto.author())) {
            throw new RuntimeException("User does not exist.");
        }
        if (!categoryService.checkIfCategoryExists(budgetDto.category().categoryId())) {
            throw new RuntimeException("Category does not exist.");
        }

        if (budgetDto.startDate().isAfter(budgetDto.endDate())) {
            throw new RuntimeException("Start date cannot be after end date.");
        }

        if (budgetDto.estimate().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Estimate cannot be negative.");
        }
        BudgetEntity budgetEntity = budgetMapper.toEntity(budgetDto);
        budgetEntity = budgetRepository.save(budgetEntity);
        return budgetMapper.toDto(budgetEntity);
    }

    public BigDecimal getTransactionBudgetTotalAmount(Long budgetId) {
        List<TransactionDto> allTransactions = transactionMapper.toDtoList(transactionRepository.findByBudgetId(budgetId));
        return allTransactions.stream()
                .map(TransactionDto::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    public BudgetDto getBudgetById(Long budgetId) {
        return budgetMapper.toDto(budgetRepository.findById(budgetId).orElse(null));
    }


    private BigDecimal calculateBudgetTotal(BudgetEntity budgetEntity) {
        return getTransactionBudgetTotalAmount(budgetEntity.getBudgetId());

    }


    public List<BudgetDto> search(String budgetType, Long categoryId, LocalDate startDate, LocalDate endDate) {
        SearchParams params = setSearchParameters(budgetType, startDate, endDate);

        String user = params.user();
        LocalDate start = params.startDate();
        LocalDate end = params.endDate();
        Sort sort = params.sort();

        return calculateBudgetEntity(budgetRepositoryCustom.findByCriteria(null, user, budgetType, categoryId, start, end, sort));
    }

    public SearchParams setSearchParameters(String budgetType, LocalDate startDate, LocalDate endDate) {
        String user = userService.getAuthenticatedUserEmail();
        LocalDate firstDayOfTheYear = LocalDate.now().with(TemporalAdjusters.firstDayOfYear());
        LocalDate lastDayOfTheMonth = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());

        if (endDate == null) {
            endDate = lastDayOfTheMonth;
        }
        if (startDate == null) {
            startDate = firstDayOfTheYear;
        }

        Sort sort = Sort.by(Sort.Order.asc("startDate"));

        return new SearchParams(user, startDate, endDate, budgetType, sort);
    }

    public record SearchParams(String user, LocalDate startDate, LocalDate endDate, String budgetType, Sort sort) {
    }
}
