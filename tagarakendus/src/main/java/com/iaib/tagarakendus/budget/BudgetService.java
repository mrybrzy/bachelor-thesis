package com.iaib.tagarakendus.budget;

import com.iaib.tagarakendus.category.CategoryService;
import com.iaib.tagarakendus.exception.ApplicationException;
import com.iaib.tagarakendus.transaction.TransactionDto;
import com.iaib.tagarakendus.transaction.TransactionMapper;
import com.iaib.tagarakendus.transaction.TransactionRepository;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserMapper;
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
    private final UserMapper userMapper;

    public List<BudgetDto> calculateBudgetEntity(List<BudgetEntity> budgetEntityList) {
        for (BudgetEntity budgetEntity : budgetEntityList) {
            budgetEntity.setTotal(calculateBudgetTotal(budgetEntity));
            BigDecimal variance = budgetEntity.getEstimate().subtract(budgetEntity.getTotal());
            budgetEntity.setVariance(variance);
            budgetEntity.setShared(userBudgetAccessRepository.existsByBudgetId(budgetEntity.getBudgetId()));
        }
        return budgetMapper.toDtoList(budgetEntityList);
    }

    public boolean checkUserCanMakeChanges(UserDto user, Long budgetId) {
        return budgetRepository.findById(budgetId)
                .map(budget -> budget.getAuthor().getUserId().equals(user.userId()) ||
                        userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndUser_UserId(budgetId, user.userId())
                                .map(access -> "editor".equals(access.getRole()))
                                .orElse(false))
                .orElse(false);
    }

    public BudgetDto createBudget(BudgetDto budgetDto) {
        if (budgetDto.category() == null) {
            throw new ApplicationException("Category is required");
        }
        if (userService.getUserByEmail(budgetDto.authorEmail()) == null) {
            throw new ApplicationException("User does not exist.");
        }
        if (!categoryService.checkIfCategoryExists(budgetDto.category().categoryId())) {
            throw new ApplicationException("Category does not exist.");
        }

        if (budgetDto.startDate().isAfter(budgetDto.endDate())) {
            throw new ApplicationException("Start date cannot be after end date.");
        }

        if (budgetDto.estimate().compareTo(BigDecimal.ZERO) < 0) {
            throw new ApplicationException("Estimate cannot be negative.");
        }
        if (budgetDto.estimate().compareTo(new BigDecimal(99999999)) > 0) {
            throw new ApplicationException("Amount exceeds the maximum allowed value 99,999,999");
        }
        BudgetEntity budgetEntity = budgetMapper.toEntity(budgetDto);
        budgetEntity.setAuthor(userMapper.toEntity(userService.getUserByEmail(budgetDto.authorEmail())));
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
        if (startDate == null) {
            throw new ApplicationException("Start date is required");
        }
        if (endDate == null) {
            throw new ApplicationException("End date is required");
        }
        if (startDate.isAfter(endDate)) {
            throw new ApplicationException("Start date cannot be after end date.");
        }
        SearchParams params = setSearchParameters(budgetType, startDate, endDate);

        Long userId = params.userId();
        LocalDate start = params.startDate();
        LocalDate end = params.endDate();
        Sort sort = params.sort();

        return calculateBudgetEntity(budgetRepositoryCustom.findByCriteria(null, userId, budgetType, categoryId, start, end, sort));
    }

    public SearchParams setSearchParameters(String budgetType, LocalDate startDate, LocalDate endDate) {
        UserDto userDto = userService.getAuthenticatedUser();
        if (userDto == null) {
            throw new ApplicationException("User does not exist.");
        }

        LocalDate firstDayOfTheYear = LocalDate.now().with(TemporalAdjusters.firstDayOfYear());
        LocalDate lastDayOfTheMonth = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());

        if (endDate == null) {
            endDate = lastDayOfTheMonth;
        } else {
            endDate = endDate.minusDays(1);
        }
        if (startDate == null) {
            startDate = firstDayOfTheYear;
        }

        Sort sort = Sort.by(Sort.Order.asc("startDate"));

        return new SearchParams(userDto.userId(), startDate, endDate, budgetType, sort);
    }

    public record SearchParams(Long userId, LocalDate startDate, LocalDate endDate, String budgetType, Sort sort) {
    }
}
