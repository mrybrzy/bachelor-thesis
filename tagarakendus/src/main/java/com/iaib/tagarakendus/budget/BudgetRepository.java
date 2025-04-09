package com.iaib.tagarakendus.budget;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<BudgetEntity, Long> {
    List<BudgetEntity> findByAuthorAndBudgetType(String author, String budgetType);

    Optional<BudgetEntity> findById(Long id);

    List<BudgetEntity> findBudgetEntitiesByAuthorAndCategory_CategoryIdAndStartDateGreaterThanEqualAndEndDateLessThanEqualAndBudgetType(String author, Long categoryCategoryId, LocalDate startDateIsGreaterThan, LocalDate endDateIsLessThan, String budgetType, Sort sort);

    List<BudgetEntity> findBudgetEntitiesByAuthorAndStartDateGreaterThanEqualAndEndDateLessThanEqualAndBudgetType(String author, LocalDate startDateIsGreaterThan, LocalDate endDateIsLessThan, String budgetType, Sort sort);

    Optional<BudgetEntity> findByBudgetIdAndBudgetType(Long budgetId, String budgetType);
}
