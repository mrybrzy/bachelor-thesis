package com.iaib.tagarakendus.budget;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<BudgetEntity, Long> {
    List<BudgetEntity> findByAuthor(String author);

    List<BudgetEntity> findByAuthorAndBudgetType(String author, String budgetType);

    Optional<BudgetEntity> findById(Long id);
}
