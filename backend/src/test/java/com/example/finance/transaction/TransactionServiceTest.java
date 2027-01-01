package com.example.finance.transaction;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.finance.account.AccountService;
import com.example.finance.category.CategoryService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class TransactionServiceTest {

    private final TransactionRepository repository = mock(TransactionRepository.class);
    private final AccountService accounts = mock(AccountService.class);
    private final TransactionService service =
            new TransactionService(repository, accounts, mock(CategoryService.class),
                    mock(org.springframework.context.ApplicationEventPublisher.class));

    @Test
    void savesNothingWhenTheAccountIsNotYours() {
        when(accounts.get(2L, 5L)).thenThrow(new IllegalStateException("not yours"));
        var request = new TransactionRequest(5L, 6L, BigDecimal.TEN, LocalDate.of(2027, 1, 1), null);

        assertThatThrownBy(() -> service.create(2L, request)).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(repository);
    }
}
