package com.example.finance.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(Long id, Long accountId, Long categoryId,
                                  BigDecimal amount, LocalDate txnDate, String note) {
}
