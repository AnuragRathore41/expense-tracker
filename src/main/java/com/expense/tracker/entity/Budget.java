package com.expense.tracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "budgets")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;      // Budget for which category

    @Column(nullable = false)
    private BigDecimal monthlyLimit; // Max spending allowed: 5000.00

    @Column(nullable = false)
    private Integer month;           // Which month: 1-12

    @Column(nullable = false)
    private Integer year;            // Which year: 2024
}