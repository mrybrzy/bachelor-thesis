package com.iaib.tagarakendus.budget;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class BudgetRepositoryImpl implements BudgetRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;


    @Override
    public List<BudgetEntity> findByCriteria(Long budgetId, Long userId, String budgetType, Long categoryId, LocalDate startDate, LocalDate endDate, Sort sort) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<BudgetEntity> query = cb.createQuery(BudgetEntity.class);
        Root<BudgetEntity> budget = query.from(BudgetEntity.class);

        List<Predicate> predicates = new ArrayList<>();

        if (budgetId != null) {
            predicates.add(cb.equal(budget.get("budgetId"), budgetId));
        }

        if (userId != null) {
            predicates.add(cb.equal(budget.get("author").get("userId"), userId));

        }
        if (budgetType != null) {
            predicates.add(cb.equal(budget.get("budgetType"), budgetType));
        }
        if (categoryId != null) {
            predicates.add(cb.equal(budget.get("category").get("categoryId"), categoryId));
        }
        predicates.add(cb.between(budget.get("startDate"), startDate, endDate));

        query.where(predicates.toArray(new Predicate[0]));

        List<Order> orders = new ArrayList<>();
        sort.forEach(order -> {
            if (order.isAscending()) {
                orders.add(cb.asc(budget.get(order.getProperty())));
            } else {
                orders.add(cb.desc(budget.get(order.getProperty())));
            }
        });

        query.orderBy(orders);

        return entityManager.createQuery(query).getResultList();
    }

}
