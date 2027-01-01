package com.example.finance.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.example.finance.TestcontainersConfig;
import com.example.finance.account.AccountRequest;
import com.example.finance.account.AccountService;
import com.example.finance.account.AccountType;
import com.example.finance.auth.User;
import com.example.finance.auth.UserRepository;
import com.example.finance.budget.BudgetRequest;
import com.example.finance.budget.BudgetService;
import com.example.finance.category.CategoryKind;
import com.example.finance.category.CategoryRequest;
import com.example.finance.category.CategoryService;
import com.example.finance.transaction.TransactionRequest;
import com.example.finance.transaction.TransactionService;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfig.class)
class BudgetAlertFlowTests {

    @Autowired UserRepository users;
    @Autowired AccountService accounts;
    @Autowired CategoryService categories;
    @Autowired BudgetService budgets;
    @Autowired TransactionService transactions;
    @Autowired OutboxRepository outbox;

    @Test
    void crossingABudgetSendsExactlyOneEvent() {
        Long user = users.save(new User("alert@example.com", "unused-hash")).getId();
        Long account = accounts.create(user,
                new AccountRequest("Cash", AccountType.CASH, BigDecimal.ZERO)).id();
        Long category = categories.create(user,
                new CategoryRequest("Food", CategoryKind.EXPENSE)).id();
        budgets.create(user, new BudgetRequest(category, YearMonth.of(2027, 1), new BigDecimal("500")));
        var spend = new TransactionRequest(account, category, new BigDecimal("600"),
                LocalDate.of(2027, 1, 2), null);
        long before = outbox.count();

        transactions.create(user, spend);
        transactions.create(user, spend);

        assertThat(outbox.count()).isEqualTo(before + 1);
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(outbox.findAll()).allMatch(e -> e.getPublishedAt() != null));
    }
}
