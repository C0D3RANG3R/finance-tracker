package com.example.finance.transaction;

import java.time.LocalDate;

public record TransactionFilter(LocalDate from, LocalDate to, Long accountId, Long categoryId) {
}
