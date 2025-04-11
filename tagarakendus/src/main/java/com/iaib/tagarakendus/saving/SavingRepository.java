package com.iaib.tagarakendus.saving;

import com.iaib.tagarakendus.expense.SavingEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavingRepository extends JpaRepository<SavingEntity, Long> {
    List<SavingEntity> findByBudgetId(Long budgetId);

    List<SavingEntity> findSavingEntitiesByBudgetId(Long budgetId, Sort sort);
}
