package com.example.finance.category;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class CategoryException extends ErrorResponseException {

    private CategoryException(HttpStatus status, String detail) {
        super(status, ProblemDetail.forStatusAndDetail(status, detail), null);
    }

    static CategoryException notFound() {
        return new CategoryException(HttpStatus.NOT_FOUND, "Category not found");
    }

    static CategoryException duplicate() {
        return new CategoryException(HttpStatus.CONFLICT, "This category already exists");
    }

    static CategoryException inUse() {
        return new CategoryException(HttpStatus.CONFLICT, "This category is used by transactions or budgets");
    }
}
