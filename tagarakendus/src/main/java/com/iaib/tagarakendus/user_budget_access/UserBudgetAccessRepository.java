package com.iaib.tagarakendus.user_budget_access;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserBudgetAccessRepository extends JpaRepository<UserBudgetAccessEntity, Long> {
    List<UserBudgetAccessEntity> findAllByBudgetId(Long budgetId);

    Optional<UserBudgetAccessEntity> findUserBudgetAccessEntityByBudgetIdAndUser_UserId(Long budgetId, Long userUserId);

    List<UserBudgetAccessEntity> findUserBudgetAccessEntitiesByUser_UserId(Long userUserId);

    Boolean existsByBudgetId(Long budgetId);

    List<UserBudgetAccessEntity> findUserBudgetAccessEntityByBudgetIdAndRole(Long budgetId, String role);

    List<UserBudgetAccessEntity> findUserBudgetAccessEntitiesByUserEmailAndRole(String userEmail, String role);
}
