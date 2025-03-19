package com.iaib.tagarakendus.expense;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "\"expense\"")
public class ExpenseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "expense_id")
    private Long expenseId;
    @Column(name = "user_email")
    private String userEmail;
    @Column(name = "budget_id")
    private Long budgetId;
    @Column(name = "amount")
    private BigDecimal amount;
    @Column(name = "description")
    private String description;
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

}
