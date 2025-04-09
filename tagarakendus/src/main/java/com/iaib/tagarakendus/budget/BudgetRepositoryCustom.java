package com.iaib.tagarakendus.budget;

import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;

public interface BudgetRepositoryCustom {
    List<BudgetEntity> findByCriteria(Long budgetId, String user, String budgetType, Long categoryId, LocalDate startDate, LocalDate endDate, Sort sort);
}
