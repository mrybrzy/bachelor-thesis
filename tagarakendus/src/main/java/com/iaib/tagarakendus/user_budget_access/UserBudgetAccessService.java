package com.iaib.tagarakendus.user_budget_access;


import com.iaib.tagarakendus.budget.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserBudgetAccessService {
    private final BudgetRepository budgetRepository;
    private final UserBudgetAccessRepository userBudgetAccessRepository;
    private final UserBudgetAccessMapper userBudgetAccessMapper;
    private final BudgetMapper budgetMapper;
    private final BudgetService budgetService;

    public UserBudgetAccessDto createUserBudgetAccess(UserBudgetAccessDto userBudgetAccessDto) {
        String userEmail = getAuthenticatedUserEmail();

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


    public String getAuthenticatedUserEmail() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }

    public List<UserBudgetAccessDto> getUsersWithAccessToBudget(Long budgetId) {
        return userBudgetAccessMapper.toDtoList(userBudgetAccessRepository.findAllByBudgetId(budgetId));
    }

    public List<BudgetDto> getBudgetsWithUserAccessByUserEmailAndTypeExpense(String userEmail) {
        List<UserBudgetAccessEntity> userBudgetAccessEntities = userBudgetAccessRepository.findUserBudgetAccessEntityByUserEmail(userEmail);
        List<BudgetEntity> budgetEntities = new ArrayList<>();

        for (UserBudgetAccessEntity userBudgetAccessEntity : userBudgetAccessEntities) {
            budgetRepository.findById(userBudgetAccessEntity.getBudgetId()).ifPresent(budgetEntity -> {
                if ("expense".equals(budgetEntity.getBudgetType())) {
                    budgetService.calculateBudgetEntity(budgetEntity);
                    budgetEntities.add(budgetEntity);
                }
            });
        }
        return budgetMapper.toDtoList(budgetEntities);
    }

    public List<BudgetDto> getBudgetsWithUserAccessByUserEmailAndTypeSaving(String userEmail) {
        List<UserBudgetAccessEntity> userBudgetAccessEntities = userBudgetAccessRepository.findUserBudgetAccessEntityByUserEmail(userEmail);
        List<BudgetEntity> budgetEntities = new ArrayList<>();

        for (UserBudgetAccessEntity userBudgetAccessEntity : userBudgetAccessEntities) {
            budgetRepository.findById(userBudgetAccessEntity.getBudgetId()).ifPresent(budgetEntity -> {
                if ("saving".equals(budgetEntity.getBudgetType())) {
                    budgetService.calculateBudgetEntity(budgetEntity);
                    budgetEntities.add(budgetEntity);
                }
            });
        }

        return budgetMapper.toDtoList(budgetEntities);
    }

    public Boolean deleteUserBudgetAccess(Long userBudgetAccessId) {
        String userEmail = getAuthenticatedUserEmail();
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
