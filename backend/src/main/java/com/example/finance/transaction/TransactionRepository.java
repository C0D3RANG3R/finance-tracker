package com.example.finance.transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {

    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    @Query("""
            select new com.example.finance.transaction.AccountCategoryTotal(
                t.accountId, t.categoryId, sum(t.amount))
            from Transaction t
            where t.userId = :userId and t.txnDate < :end
            group by t.accountId, t.categoryId
            """)
    List<AccountCategoryTotal> totalsBefore(Long userId, LocalDate end);

    // One query for all categories, instead of one query per budget
    @Query("""
            select new com.example.finance.transaction.CategoryTotal(t.categoryId, sum(t.amount))
            from Transaction t
            where t.userId = :userId and t.txnDate >= :start and t.txnDate < :end
            group by t.categoryId
            """)
    List<CategoryTotal> totalsByCategory(Long userId, LocalDate start, LocalDate end);
}
