package com.example.finance.budget;

import java.math.BigDecimal;
import java.time.YearMonth;

public record BudgetResponse(Long id, Long categoryId, YearMonth month, BigDecimal limitAmount,
                             BigDecimal spent, BigDecimal remaining, boolean exceeded) {

    static BudgetResponse of(Budget budget, BigDecimal spent) {
        BigDecimal limit = budget.getLimitAmount();
        return new BudgetResponse(budget.getId(), budget.getCategoryId(),
                YearMonth.from(budget.getMonth()), limit, spent, limit.subtract(spent),
                // compareTo, because equals treats 100 and 100.00 as different
                spent.compareTo(limit) > 0);
    }
}
