package com.example.finance.transaction;

import java.time.YearMonth;

public record SpendingChanged(Long userId, Long categoryId, YearMonth month) {
}
