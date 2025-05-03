package com.iaib.tagarakendus.budget;

import com.iaib.tagarakendus.category.CategoryEntity;
import com.iaib.tagarakendus.user.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@Table(name = "\"budget\"")
@ToString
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
