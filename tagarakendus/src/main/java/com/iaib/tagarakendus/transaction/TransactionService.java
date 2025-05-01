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

        if (total == null || estimate == null) {
            log.warn("Budget total or estimate is null for budget ID: {}", budgetEntity.getBudgetId());
            return;
        }

        BigDecimal threshold = estimate.multiply(BigDecimal.valueOf(0.9));

        String budgetType = budgetEntity.getBudgetType();
        String notificationType;
        BigDecimal difference;


        if (budgetType.equals("expense")) {
            if (total.compareTo(estimate) > 0) {
                notificationType = "expenseOver";
                difference = total.subtract(estimate);
            } else if (total.compareTo(threshold) > 0) {
                notificationType = "expenseUnder";
                difference = estimate.subtract(total);
            } else {
                return;
            }
        } else {
            if (total.compareTo(estimate) > 0) {
                notificationType = "savingOver";
                difference = total.subtract(estimate);
            } else if (total.compareTo(threshold) > 0) {
                notificationType = "savingUnder";
                difference = estimate.subtract(total);
            } else {
                return;
            }
        }

        log.info("Budget total {} the estimate. Sending notification of type: {}",
                total.compareTo(estimate) > 0 ? "exceeds" : "approaches", notificationType);

        notificationService.sendRealTimeNotification(null, budgetEntity.getBudgetId(), notificationType, difference, null);
    }

    public boolean deleteTransactionById(Long transactionId) {
        Optional<TransactionEntity> transactionEntity = transactionRepository.findById(transactionId);
        if (transactionEntity.isEmpty()) {
            throw new ApplicationException("NO_TRANSACTION");
        }

        UserDto user = userService.getAuthenticatedUser();
        if (budgetService.checkUserCanMakeChanges(user, transactionEntity.get().getBudgetId())) {

            transactionRepository.deleteById(transactionId);
            return true;
        }
        throw new ApplicationException("NO_PERMISSION");
    }

}
