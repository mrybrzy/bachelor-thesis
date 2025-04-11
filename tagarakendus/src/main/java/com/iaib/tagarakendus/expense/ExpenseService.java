package com.iaib.tagarakendus.expense;

import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.user.UserRepository;
import com.iaib.tagarakendus.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseService {

    private static final String EXPENSE = "expense";
    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;
    private final UserRepository userRepository;
    private final BudgetRepository budgetRepository;
    private final BudgetService budgetService;
    private final UserService userService;

    public ExpenseDto createExpense(ExpenseDto expenseDto) {
        String authUser = userService.getAuthenticatedUserEmail();

        if (userRepository.findByEmail(expenseDto.userEmail()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No such user");
        }
        Optional<BudgetEntity> budgetEntity = budgetRepository.findById(expenseDto.budgetId());
        if (budgetEntity.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No such budget");
        }
        if (!budgetService.checkUserCanMakeChanges(authUser, budgetEntity.get().getBudgetId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No permission to make changes to this expense budget");
        }
        if (!budgetEntity.get().getBudgetType().equals(EXPENSE)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid budget type");
        }
        if (!(expenseDto.amount().compareTo(BigDecimal.ZERO) > 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid amount");
        }

        ExpenseEntity expenseEntity = expenseMapper.toEntity(expenseDto);
        expenseEntity = expenseRepository.save(expenseEntity);
        return expenseMapper.toDto(expenseEntity);
    }


    public List<ExpenseDto> getExpensesByBudgetId(Long budgetId) {
        Optional<BudgetEntity> budgetEntity = budgetRepository.findById(budgetId);
        if (budgetEntity.isEmpty()) {
            throw new IllegalArgumentException("No such budget");
        }
        return expenseMapper.toDtoList(expenseRepository.findByBudgetId(budgetId));
    }

    public List<ExpenseDto> getExpensesByBudgetIdSortedByCreatedAt(Long budgetId) {
        Sort sort = Sort.by(Sort.Order.asc("createdAt"));
        return expenseMapper.toDtoList(expenseRepository.findExpenseEntitiesByBudgetId(budgetId, sort));
    }

//    public List<ExpenseDto> getExpensesByUserEmailForBudgetsWithAccessRoleEditor(String useremail) {
//          // todo
//        findUserBudgetAccessEntitiesByUserEmailAndRole(useremail, "editor");
//
//    }
}
