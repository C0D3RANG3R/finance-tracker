package com.example.finance.budget;

import com.example.finance.category.CategoryService;
import com.example.finance.outbox.Outbox;
import com.example.finance.transaction.SpendingChanged;
import com.example.finance.transaction.TransactionService;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BudgetAlertService {

    static final String TOPIC = "budget-alerts";

    private final BudgetRepository budgets;
    private final TransactionService transactions;
    private final CategoryService categories;
    private final Outbox outbox;

    public BudgetAlertService(BudgetRepository budgets, TransactionService transactions,
                              CategoryService categories, Outbox outbox) {
        this.budgets = budgets;
        this.transactions = transactions;
        this.categories = categories;
        this.outbox = outbox;
    }

    @EventListener
    public void on(SpendingChanged event) {
        evaluate(event.userId(), event.categoryId(), event.month());
    }

    @Transactional
    public void evaluate(Long userId, Long categoryId, YearMonth month) {
        budgets.findByUserIdAndCategoryIdAndMonth(userId, categoryId, month.atDay(1))
                .ifPresent(budget -> {
                    BigDecimal spent = transactions.totalsByCategory(userId, month)
                            .getOrDefault(categoryId, BigDecimal.ZERO);
                    boolean exceeded = spent.compareTo(budget.getLimitAmount()) > 0;
                    if (exceeded && !budget.isAlerted()) {
                        UUID eventId = UUID.randomUUID();
                        outbox.add(eventId, TOPIC, String.valueOf(userId), new BudgetExceeded(
                                eventId, userId, categories.get(userId, categoryId).name(),
                                month, budget.getLimitAmount(), spent));
                    }
                    // Back under the limit clears the flag, so a new crossing alerts again
                    if (exceeded != budget.isAlerted()) {
                        budget.markAlerted(exceeded);
                    }
                });
    }
}
