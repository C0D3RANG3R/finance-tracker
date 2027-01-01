package com.example.finance.transaction;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long accountId;
    private Long categoryId;
    private BigDecimal amount;
    private LocalDate txnDate;
    private String note;

    protected Transaction() {
    }

    public Transaction(Long userId, TransactionRequest request) {
        this.userId = userId;
        update(request);
    }

    public void update(TransactionRequest request) {
        this.accountId = request.accountId();
        this.categoryId = request.categoryId();
        this.amount = request.amount();
        this.txnDate = request.txnDate();
        this.note = request.note();
    }

    TransactionResponse toResponse() {
        return new TransactionResponse(id, accountId, categoryId, amount, txnDate, note);
    }
}
