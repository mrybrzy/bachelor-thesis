package com.iaib.tagarakendus.transaction;

import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetMapper;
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
    private final BudgetMapper budgetMapper;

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

//        if (LocalDate.now().isAfter(budgetEntity.get().getEndDate())) {
//            throw new ApplicationException( "Budget end date already past");
//        } //todo

        TransactionEntity transactionEntity = transactionMapper.toEntity(transactionDto);
        transactionEntity.setUser(userMapper.toEntity(userService.getUserByEmail(transactionDto.userEmail())));
        transactionEntity = transactionRepository.save(transactionEntity);
        notificationService.sendRealTimeNotification(authUser, budgetMapper.toDto(budgetEntity.get()), "transactionAdded", transactionDto.amount(), null);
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
}
