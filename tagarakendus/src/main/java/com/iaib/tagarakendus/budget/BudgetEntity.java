package com.iaib.tagarakendus.budget;

import com.iaib.tagarakendus.category.CategoryEntity;
import com.iaib.tagarakendus.user.UserEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@Table(name = "\"budget\"")
public class BudgetEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "budget_id")
    private Long budgetId;
    @OneToOne
    @JoinColumn(name = "author_id")
    private UserEntity author;
    @Column(name = "budget_type")
    private String budgetType;
    @Column(name = "estimate")
    private BigDecimal estimate;
    @Column(name = "description")
    private String description;
    @Column(name = "start_date")
    private LocalDate startDate;
    @Column(name = "end_date")
    private LocalDate endDate;
    @Transient
    private BigDecimal total;
    @Transient
    private BigDecimal variance;
    @Transient
    private Boolean shared = false;
    @ManyToOne
    @JoinColumn(name = "category_id")
    private CategoryEntity category;
}
