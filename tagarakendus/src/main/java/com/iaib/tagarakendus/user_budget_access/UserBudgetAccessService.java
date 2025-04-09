package com.iaib.tagarakendus.user_budget_access;


import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserBudgetAccessService {
    private final BudgetRepository budgetRepository;
    private final UserBudgetAccessRepository userBudgetAccessRepository;
    private final UserBudgetAccessMapper userBudgetAccessMapper;
    private final BudgetService budgetService;
    private final static String EXPENSE = "expense";
    private final static String SAVING = "saving";
    private final UserService userService;

    public UserBudgetAccessDto createUserBudgetAccess(UserBudgetAccessDto userBudgetAccessDto) {
        String userEmail = userService.getAuthenticatedUserEmail();

        BudgetEntity budgetToAddUserTo = budgetRepository.findById(userBudgetAccessDto.budgetId())
                .orElseThrow(() -> new IllegalArgumentException("Budget not found"));

        if (!budgetToAddUserTo.getAuthor().equals(userEmail)) {
            throw new IllegalArgumentException("User is not authorized to modify this budget");
        }

        if (budgetToAddUserTo.getAuthor().equals(userBudgetAccessDto.userEmail())) {
            throw new IllegalArgumentException("User is author");
        }

        if (!budgetService.checkUserCanMakeChanges(userEmail, budgetToAddUserTo.getBudgetId())) {
            throw new IllegalStateException("User does not have access to modify this budget");
        }
        Optional<UserBudgetAccessEntity> existingAccess = userBudgetAccessRepository
                .findUserBudgetAccessEntityByBudgetIdAndUserEmail(budgetToAddUserTo.getBudgetId(), userBudgetAccessDto.userEmail());

        if (existingAccess.isPresent()) {
            throw new IllegalStateException("User already has access");
        }

        String role = userBudgetAccessDto.role().toLowerCase();
        if (!List.of("viewer", "editor").contains(role)) {
            throw new IllegalArgumentException("Invalid role: " + userBudgetAccessDto.role());
        }

        UserBudgetAccessEntity userBudgetAccessEntity = userBudgetAccessMapper.toEntity(userBudgetAccessDto);
        userBudgetAccessEntity = userBudgetAccessRepository.save(userBudgetAccessEntity);

        return userBudgetAccessMapper.toDto(userBudgetAccessEntity);
    }


    public List<UserBudgetAccessDto> getUsersWithAccessToBudget(Long budgetId) {
        return userBudgetAccessMapper.toDtoList(userBudgetAccessRepository.findAllByBudgetId(budgetId));
    }

    public List<BudgetDto> getBudgetsWithUserAccessByUserEmailAndTypeExpense(String userEmail) {
        List<UserBudgetAccessEntity> userBudgetAccessEntities = userBudgetAccessRepository.findUserBudgetAccessEntityByUserEmail(userEmail);

        List<BudgetEntity> budgetEntities = userBudgetAccessEntities.stream()
                .map(userBudgetAccessEntity -> budgetRepository.findByBudgetIdAndBudgetType(userBudgetAccessEntity.getBudgetId(), EXPENSE))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());

        return budgetService.calculateBudgetEntity(budgetEntities);


    }

    public List<BudgetDto> getBudgetsWithUserAccessByUserEmailAndTypeSaving(String userEmail) {
        List<UserBudgetAccessEntity> userBudgetAccessEntities = userBudgetAccessRepository.findUserBudgetAccessEntityByUserEmail(userEmail);

        List<BudgetEntity> budgetEntities = userBudgetAccessEntities.stream()
                .map(userBudgetAccessEntity -> budgetRepository.findByBudgetIdAndBudgetType(userBudgetAccessEntity.getBudgetId(), SAVING))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());

        return budgetService.calculateBudgetEntity(budgetEntities);

    }


    public Boolean deleteUserBudgetAccess(Long userBudgetAccessId) {
        String userEmail = userService.getAuthenticatedUserEmail();
        Optional<BudgetEntity> budgetEntity = budgetRepository.findById(userBudgetAccessId);
        if (budgetService.checkUserCanMakeChanges(userEmail, budgetEntity.get().getBudgetId())) {
            Optional<UserBudgetAccessEntity> userBudgetAccess = userBudgetAccessRepository.findById(userBudgetAccessId);
            if (userBudgetAccess.isPresent()) {
                userBudgetAccessRepository.deleteById(userBudgetAccessId);
                return true;
            }
        }
        return false;
    }


}
