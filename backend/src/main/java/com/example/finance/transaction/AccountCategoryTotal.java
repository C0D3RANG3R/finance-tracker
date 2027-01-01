package com.example.finance.transaction;

import java.math.BigDecimal;

public record AccountCategoryTotal(Long accountId, Long categoryId, BigDecimal total) {
}
