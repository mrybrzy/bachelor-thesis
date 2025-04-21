package com.iaib.tagarakendus.transaction;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.exception.ApplicationException;
import com.iaib.tagarakendus.notification.NotificationService;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserMapper;
import com.iaib.tagarakendus.user.UserRepository;
import com.iaib.tagarakendus.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final UserRepository userRepository;
    private final BudgetRepository budgetRepository;
    private final BudgetService budgetService;
    private final UserService userService;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    public TransactionDto createTransaction(TransactionDto transactionDto) {
        UserDto authUser = userService.getAuthenticatedUser();
        if (userRepository.findUserEntityByEmail(transactionDto.userEmail()).isEmpty()) {
            throw new ApplicationException("NO_USER");
        }
        Optional<BudgetEntity> budgetEntity = budgetRepository.findById(transactionDto.budgetId());
        if (budgetEntity.isEmpty()) {
            throw new ApplicationException("NO_BUDGET");
        }
        if (!budgetService.checkUserCanMakeChanges(authUser, budgetEntity.get().getBudgetId())) {
            throw new ApplicationException("NO_PERMISSION");
        }
        if (!List.of("expense", "saving").contains(budgetEntity.get().getBudgetType())) {
            throw new ApplicationException("INVALID_BUDGET_TYPE");
        }
        if (!(transactionDto.amount().compareTo(BigDecimal.ZERO) > 0)) {
            throw new ApplicationException("INVALID_AMOUNT");
        }
        if (transactionDto.amount().compareTo(new BigDecimal(99999999)) > 0) {
            throw new ApplicationException("ESTIMATE_CAN_NOT_BE_GREATER_THAN_ESTIMATE");
        }

        TransactionEntity transactionEntity = transactionMapper.toEntity(transactionDto);
        transactionEntity.setUser(userMapper.toEntity(userService.getUserByEmail(transactionDto.userEmail())));
        transactionEntity = transactionRepository.save(transactionEntity);
        notificationService.sendRealTimeNotification(authUser.email(), budgetEntity.get().getBudgetId(), "transactionAdded", transactionDto.amount(), null);
        checkBudgetAmountAndSendNotification(budgetEntity.get());
        return transactionMapper.toDto(transactionEntity);
    }


    public List<TransactionDto> getTransactionsByBudgetId(Long budgetId) {
        Optional<BudgetEntity> budgetEntity = budgetRepository.findById(budgetId);
        if (budgetEntity.isEmpty()) {
            throw new ApplicationException("NO_BUDGET");
        }
        return transactionMapper.toDtoList(transactionRepository.findByBudgetId(budgetId));
    }

    public List<TransactionDto> getTransactionsByBudgetIdSortedByCreatedAt(Long budgetId) {
        Sort sort = Sort.by(Sort.Order.asc("createdAt"));
        return transactionMapper.toDtoList(transactionRepository.findTransactionEntitiesByBudgetId(budgetId, sort));
    }

    public void checkBudgetAmountAndSendNotification(BudgetEntity budgetEntity) {
        BudgetDto budgetDto = budgetService.calculateBudgetEntity(List.of(budgetEntity)).get(0);

        BigDecimal total = budgetDto.total();
        BigDecimal estimate = budgetDto.estimate();

        if (estimate == null || total == null) {
            log.warn("Budget total or estimate is null for budget ID: {}", budgetEntity.getBudgetId());
            return;
        }

        BigDecimal threshold = estimate.multiply(BigDecimal.valueOf(0.9));


        if (total.compareTo(estimate) > 0) {
            log.info("Budget total exceeds the estimate. Sending over-budget notification.");
            notificationService.sendRealTimeNotification(null, budgetEntity.getBudgetId(), "budgetOver", total.subtract(estimate), null);
        } else if (total.compareTo(threshold) > 0) {
            log.info("Budget total exceeds 90% of the estimate. Sending warning notification.");
            notificationService.sendRealTimeNotification(null, budgetEntity.getBudgetId(), "budgetUnder", estimate.subtract(total), null);

        }
    }

    public boolean deleteTransactionById(Long transactionId) {
        if (!transactionRepository.existsById(transactionId)) {
            return false;
        }

        transactionRepository.deleteById(transactionId);
        return true;
    }

}
