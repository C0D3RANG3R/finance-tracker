package com.example.finance.account;

import java.math.BigDecimal;

public record AccountResponse(Long id, String name, AccountType type, BigDecimal openingBalance) {

    static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getName(),
                account.getType(), account.getOpeningBalance());
    }
}
