package com.example.finance.budget;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "budgets")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long categoryId;
    private LocalDate month;
    private BigDecimal limitAmount;
    private Instant alertedAt;

    protected Budget() {
    }

    public Budget(Long userId, Long categoryId, LocalDate month, BigDecimal limitAmount) {
        this.userId = userId;
        this.categoryId = categoryId;
        this.month = month;
        this.limitAmount = limitAmount;
    }

    public void changeLimit(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }

    public boolean isAlerted() {
        return alertedAt != null;
    }

    public void markAlerted(boolean alerted) {
        this.alertedAt = alerted ? Instant.now() : null;
    }

    public Long getId() {
        return id;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public LocalDate getMonth() {
        return month;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }
}
