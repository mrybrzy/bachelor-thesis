package com.iaib.tagarakendus.budget;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface BudgetRepository extends JpaRepository<BudgetEntity, Long> {


    @Query("SELECT b FROM BudgetEntity b ORDER BY b.startDate ASC LIMIT 1")
    Optional<BudgetEntity> findBudgetWithEarliestStartDate();

    BudgetEntity getBudgetEntityByBudgetId(Long budgetId);
}
