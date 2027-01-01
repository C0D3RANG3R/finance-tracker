package com.example.finance.dashboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.finance.account.AccountResponse;
import com.example.finance.account.AccountService;
import com.example.finance.account.AccountType;
import com.example.finance.budget.BudgetService;
import com.example.finance.category.CategoryKind;
import com.example.finance.category.CategoryResponse;
import com.example.finance.category.CategoryService;
import com.example.finance.transaction.AccountCategoryTotal;
import com.example.finance.transaction.TransactionService;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DashboardServiceTest {

    private final AccountService accounts = mock(AccountService.class);
    private final CategoryService categories = mock(CategoryService.class);
    private final TransactionService transactions = mock(TransactionService.class);
    private final DashboardService service =
            new DashboardService(accounts, categories, transactions, mock(BudgetService.class));

    @Test
    void calculatesTotalsAndBalance() {
        YearMonth month = YearMonth.of(2027, 1);
        when(categories.list(1L)).thenReturn(List.of(
                new CategoryResponse(10L, "Salary", CategoryKind.INCOME),
                new CategoryResponse(11L, "Food", CategoryKind.EXPENSE)));
        when(accounts.list(1L)).thenReturn(List.of(
                new AccountResponse(5L, "Bank", AccountType.BANK, new BigDecimal("100"))));
        when(transactions.totalsByCategory(1L, month))
                .thenReturn(Map.of(10L, new BigDecimal("1000"), 11L, new BigDecimal("300")));
        when(transactions.totalsUpTo(1L, month)).thenReturn(List.of(
                new AccountCategoryTotal(5L, 10L, new BigDecimal("1000")),
                new AccountCategoryTotal(5L, 11L, new BigDecimal("300"))));

        DashboardResponse result = service.summary(1L, month);

        assertThat(result.net()).isEqualByComparingTo("700");
        assertThat(result.accounts().getFirst().balance()).isEqualByComparingTo("800");
        assertThat(result.expenseByCategory()).hasSize(1);
    }
}
