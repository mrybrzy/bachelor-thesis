package com.iaib.tagarakendus.transaction;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    List<TransactionEntity> findByBudgetId(Long budgetId);

    List<TransactionEntity> findTransactionEntitiesByBudgetId(Long budgetId, Sort sort);
}
