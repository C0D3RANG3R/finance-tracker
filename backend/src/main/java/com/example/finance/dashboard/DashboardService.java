package com.example.finance.dashboard;

import com.example.finance.account.AccountService;
import com.example.finance.budget.BudgetService;
import com.example.finance.category.CategoryKind;
import com.example.finance.category.CategoryResponse;
import com.example.finance.category.CategoryService;
import com.example.finance.dashboard.DashboardResponse.AccountBalance;
import com.example.finance.dashboard.DashboardResponse.CategorySpend;
import com.example.finance.transaction.AccountCategoryTotal;
import com.example.finance.transaction.TransactionService;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final AccountService accounts;
    private final CategoryService categories;
    private final TransactionService transactions;
    private final BudgetService budgets;

    public DashboardService(AccountService accounts, CategoryService categories,
                            TransactionService transactions, BudgetService budgets) {
        this.accounts = accounts;
        this.categories = categories;
        this.transactions = transactions;
        this.budgets = budgets;
    }

    // One snapshot, so all the figures agree with each other
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public DashboardResponse summary(Long userId, YearMonth month) {
        Map<Long, CategoryResponse> byId = categories.list(userId).stream()
                .collect(Collectors.toMap(CategoryResponse::id, Function.identity()));
        Map<Long, BigDecimal> monthTotals = transactions.totalsByCategory(userId, month);

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        for (var entry : monthTotals.entrySet()) {
            if (byId.get(entry.getKey()).kind() == CategoryKind.INCOME) {
                income = income.add(entry.getValue());
            } else {
                expense = expense.add(entry.getValue());
            }
        }

        List<CategorySpend> spend = monthTotals.entrySet().stream()
                .filter(e -> byId.get(e.getKey()).kind() == CategoryKind.EXPENSE)
                .map(e -> new CategorySpend(e.getKey(), byId.get(e.getKey()).name(), e.getValue()))
                .sorted(Comparator.comparing(CategorySpend::total).reversed())
                .toList();

        List<AccountCategoryTotal> history = transactions.totalsUpTo(userId, month);
        List<AccountBalance> balances = accounts.list(userId).stream()
                .map(account -> new AccountBalance(account.id(), account.name(),
                        history.stream()
                                .filter(t -> t.accountId().equals(account.id()))
                                .map(t -> byId.get(t.categoryId()).kind() == CategoryKind.INCOME
                                        ? t.total() : t.total().negate())
                                .reduce(account.openingBalance(), BigDecimal::add)))
                .toList();

        return new DashboardResponse(month, income, expense, income.subtract(expense),
                spend, balances, budgets.list(userId, month));
    }
}
