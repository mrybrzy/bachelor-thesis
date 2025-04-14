package com.iaib.tagarakendus.transaction;

import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.exception.ApplicationException;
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

    public TransactionDto createTransaction(TransactionDto transactionDto) {
        UserDto authUser = userService.getAuthenticatedUser();
        if (userRepository.findUserEntityByEmail(transactionDto.userEmail()).isEmpty()) {
            throw new ApplicationException("No such user");
        }
        Optional<BudgetEntity> budgetEntity = budgetRepository.findById(transactionDto.budgetId());
        if (budgetEntity.isEmpty()) {
            throw new ApplicationException("No such budget");
        }
        if (!budgetService.checkUserCanMakeChanges(authUser, budgetEntity.get().getBudgetId())) {
            throw new ApplicationException("No permission to make changes to this transaction budget");
        }
        if (!List.of("expense", "saving").contains(budgetEntity.get().getBudgetType())) {
            throw new ApplicationException("Invalid budget type");
        }
        if (!(transactionDto.amount().compareTo(BigDecimal.ZERO) > 0)) {
            throw new ApplicationException("Invalid amount, must be greater than zero ");
        }
        if (transactionDto.amount().compareTo(new BigDecimal(99999999)) > 0) {
            throw new ApplicationException("Amount exceeds the maximum allowed value 99,999,999");
        }

//        if (LocalDate.now().isAfter(budgetEntity.get().getEndDate())) {
//            throw new ApplicationException( "Budget end date already past");
//        } //todo

        TransactionEntity transactionEntity = transactionMapper.toEntity(transactionDto);
        transactionEntity.setUser(userMapper.toEntity(userService.getUserByEmail(transactionDto.userEmail())));
        transactionEntity = transactionRepository.save(transactionEntity);
        return transactionMapper.toDto(transactionEntity);
    }


    public List<TransactionDto> getTransactionsByBudgetId(Long budgetId) {
        Optional<BudgetEntity> budgetEntity = budgetRepository.findById(budgetId);
        if (budgetEntity.isEmpty()) {
            throw new ApplicationException("No such budget");
        }
        return transactionMapper.toDtoList(transactionRepository.findByBudgetId(budgetId));
    }

    public List<TransactionDto> getTransactionsByBudgetIdSortedByCreatedAt(Long budgetId) {
        Sort sort = Sort.by(Sort.Order.asc("createdAt"));
        return transactionMapper.toDtoList(transactionRepository.findTransactionEntitiesByBudgetId(budgetId, sort));
    }
}
