package com.example.finance.transaction;

import com.example.finance.account.AccountService;
import com.example.finance.category.CategoryService;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransactionService {

    private final TransactionRepository transactions;
    private final AccountService accounts;
    private final CategoryService categories;

    private final ApplicationEventPublisher events;

    public TransactionService(TransactionRepository transactions, AccountService accounts,
                              CategoryService categories, ApplicationEventPublisher events) {
        this.events = events;
        this.transactions = transactions;
        this.accounts = accounts;
        this.categories = categories;
    }

    public PageResponse list(Long userId, TransactionFilter filter, int page, int size) {
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 100),
                Sort.by(Sort.Direction.DESC, "txnDate", "id"));
        Page<Transaction> result = transactions.findAll(matching(userId, filter), pageRequest);
        return new PageResponse(result.map(Transaction::toResponse).getContent(),
                result.getNumber(), result.getSize(), result.getTotalElements());
    }

    public Map<Long, BigDecimal> totalsByCategory(Long userId, YearMonth month) {
        return transactions
                .totalsByCategory(userId, month.atDay(1), month.plusMonths(1).atDay(1))
                .stream()
                .collect(Collectors.toMap(CategoryTotal::categoryId, CategoryTotal::total));
    }

    public List<AccountCategoryTotal> totalsUpTo(Long userId, YearMonth month) {
        return transactions.totalsBefore(userId, month.plusMonths(1).atDay(1));
    }

    public TransactionResponse get(Long userId, Long id) {
        return find(userId, id).toResponse();
    }

    @Transactional
    public TransactionResponse create(Long userId, TransactionRequest request) {
        checkOwnership(userId, request);
        Transaction saved = transactions.save(new Transaction(userId, request));
        spendingChanged(userId, saved.toResponse());
        return saved.toResponse();
    }

    @Transactional
    public TransactionResponse update(Long userId, Long id, TransactionRequest request) {
        Transaction transaction = find(userId, id);
        TransactionResponse before = transaction.toResponse();
        checkOwnership(userId, request);
        transaction.update(request);
        spendingChanged(userId, before);   // it may have left a category or month
        spendingChanged(userId, transaction.toResponse());
        return transaction.toResponse();
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Transaction transaction = find(userId, id);
        transactions.delete(transaction);
        spendingChanged(userId, transaction.toResponse());
    }

    // Listeners run now, inside the same database transaction
    private void spendingChanged(Long userId, TransactionResponse t) {
        events.publishEvent(new SpendingChanged(userId, t.categoryId(), YearMonth.from(t.txnDate())));
    }

    // Both calls throw 404 if the record is not this user's
    private void checkOwnership(Long userId, TransactionRequest request) {
        accounts.get(userId, request.accountId());
        categories.get(userId, request.categoryId());
    }

    private Transaction find(Long userId, Long id) {
        return transactions.findByIdAndUserId(id, userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
    }

    private static Specification<Transaction> matching(Long userId, TransactionFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> where = new ArrayList<>();
            where.add(cb.equal(root.get("userId"), userId));   // always applied
            if (filter.from() != null) {
                where.add(cb.greaterThanOrEqualTo(root.get("txnDate"), filter.from()));
            }
            if (filter.to() != null) {
                where.add(cb.lessThanOrEqualTo(root.get("txnDate"), filter.to()));
            }
            if (filter.accountId() != null) {
                where.add(cb.equal(root.get("accountId"), filter.accountId()));
            }
            if (filter.categoryId() != null) {
                where.add(cb.equal(root.get("categoryId"), filter.categoryId()));
            }
            return cb.and(where.toArray(Predicate[]::new));
        };
    }
}
