package com.example.finance.dashboard;

import com.example.finance.budget.BudgetResponse;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record DashboardResponse(
        YearMonth month,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal net,
        List<CategorySpend> expenseByCategory,
        List<AccountBalance> accounts,
        List<BudgetResponse> budgets) {

    public record CategorySpend(Long categoryId, String name, BigDecimal total) {
    }

    // balance at the end of the selected month
    public record AccountBalance(Long accountId, String name, BigDecimal balance) {
    }
}
