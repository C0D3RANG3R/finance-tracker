package com.example.finance.budget;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

// The message the notification service will receive
public record BudgetExceeded(UUID eventId, Long userId, String categoryName, YearMonth month,
                             BigDecimal limitAmount, BigDecimal spent) {
}
