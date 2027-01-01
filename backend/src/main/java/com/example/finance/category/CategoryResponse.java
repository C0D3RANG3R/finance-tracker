package com.example.finance.category;

public record CategoryResponse(Long id, String name, CategoryKind kind) {

    static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getKind());
    }
}
