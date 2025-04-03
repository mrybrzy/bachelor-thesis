package com.iaib.tagarakendus.budget;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BudgetRepository extends JpaRepository<BudgetEntity, Long> {
    List<BudgetEntity> findByAuthor(String author);

    List<BudgetEntity> findByAuthorAndBudgetType(String author, String budgetType);
}
