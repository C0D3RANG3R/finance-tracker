package com.example.finance.budget;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class BudgetResponseTest {

    private final Budget budget =
            new Budget(1L, 2L, LocalDate.of(2027, 1, 1), new BigDecimal("100.00"));

    @Test
    void spendingExactlyTheLimitDoesNotExceedIt() {
        assertThat(BudgetResponse.of(budget, new BigDecimal("100")).exceeded()).isFalse();
        assertThat(BudgetResponse.of(budget, new BigDecimal("100.01")).exceeded()).isTrue();
    }
}
