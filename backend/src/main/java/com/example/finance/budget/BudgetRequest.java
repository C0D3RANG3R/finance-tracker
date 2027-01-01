package com.example.finance.budget;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.YearMonth;

public record BudgetRequest(
        @NotNull Long categoryId,
        @NotNull YearMonth month,
        @NotNull @Positive @Digits(integer = 15, fraction = 2) BigDecimal limitAmount) {
}
