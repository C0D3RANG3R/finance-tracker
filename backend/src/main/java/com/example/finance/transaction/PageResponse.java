package com.example.finance.transaction;

import java.util.List;

public record PageResponse(List<TransactionResponse> items, int page, int size, long totalItems) {
}
