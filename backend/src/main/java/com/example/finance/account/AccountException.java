package com.example.finance.account;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class AccountException extends ErrorResponseException {

    private AccountException(HttpStatus status, String detail) {
        super(status, ProblemDetail.forStatusAndDetail(status, detail), null);
    }

    static AccountException notFound() {
        return new AccountException(HttpStatus.NOT_FOUND, "Account not found");
    }

    static AccountException duplicateName() {
        return new AccountException(HttpStatus.CONFLICT, "You already have an account with this name");
    }

    static AccountException inUse() {
        return new AccountException(HttpStatus.CONFLICT, "This account has transactions");
    }
}
