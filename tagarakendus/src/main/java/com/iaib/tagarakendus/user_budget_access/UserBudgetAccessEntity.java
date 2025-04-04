package com.iaib.tagarakendus.user_budget_access;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "\"user_budget_access\"")
public class UserBudgetAccessEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_budget_access_id")
    private Long userBudgetAccessId;
    @Column(name = "budget_id")
    private Long budgetId;
    @Column(name = "user_email")
    private String userEmail;
    @Column(name = "role")
    private String role;
}
