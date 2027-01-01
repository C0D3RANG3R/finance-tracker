package com.example.finance.budget;

import com.example.finance.category.CategoryKind;
import com.example.finance.category.CategoryService;
import com.example.finance.transaction.TransactionService;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BudgetService {

    private final BudgetRepository budgets;
    private final CategoryService categories;
    private final TransactionService transactions;

    public BudgetService(BudgetRepository budgets, CategoryService categories,
                         TransactionService transactions) {
        this.budgets = budgets;
        this.categories = categories;
        this.transactions = transactions;
    }

    public List<BudgetResponse> list(Long userId, YearMonth month) {
        Map<Long, BigDecimal> spent = transactions.totalsByCategory(userId, month);
        return budgets.findAllByUserIdAndMonthOrderById(userId, month.atDay(1)).stream()
                .map(b -> BudgetResponse.of(b, spent.getOrDefault(b.getCategoryId(), BigDecimal.ZERO)))
                .toList();
    }

    public BudgetResponse create(Long userId, BudgetRequest request) {
        // get() throws 404 for a category that is not this user's
        if (categories.get(userId, request.categoryId()).kind() != CategoryKind.EXPENSE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Budgets are only for expense categories");
        }
        Budget budget = new Budget(userId, request.categoryId(), request.month().atDay(1),
                request.limitAmount());
        try {
            return withSpent(userId, budgets.saveAndFlush(budget));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A budget already exists for this category and month");
        }
    }

    public BudgetResponse changeLimit(Long userId, Long id, LimitRequest request) {
        Budget budget = find(userId, id);
        budget.changeLimit(request.limitAmount());
        return withSpent(userId, budgets.save(budget));
    }

    public void delete(Long userId, Long id) {
        budgets.delete(find(userId, id));
    }

    private Budget find(Long userId, Long id) {
        return budgets.findByIdAndUserId(id, userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Budget not found"));
    }

    private BudgetResponse withSpent(Long userId, Budget budget) {
        Map<Long, BigDecimal> spent =
                transactions.totalsByCategory(userId, YearMonth.from(budget.getMonth()));
        return BudgetResponse.of(budget, spent.getOrDefault(budget.getCategoryId(), BigDecimal.ZERO));
    }
}
