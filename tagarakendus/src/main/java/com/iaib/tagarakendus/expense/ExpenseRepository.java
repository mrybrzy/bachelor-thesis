package com.iaib.tagarakendus.expense;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Long> {
    List<ExpenseEntity> findByBudgetId(Long budgetId);

    List<ExpenseEntity> findExpenseEntitiesByBudgetId(Long budgetId, Sort sort);
}
