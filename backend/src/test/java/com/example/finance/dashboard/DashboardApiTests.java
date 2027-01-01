package com.example.finance.dashboard;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.finance.TestcontainersConfig;
import com.example.finance.account.AccountRequest;
import com.example.finance.account.AccountService;
import com.example.finance.account.AccountType;
import com.example.finance.auth.User;
import com.example.finance.auth.UserRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
class DashboardApiTests {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository users;
    @Autowired AccountService accounts;

    @Test
    void showsOnlyTheCallersData() throws Exception {
        Long owner = users.save(new User("dash-owner@example.com", "unused-hash")).getId();
        Long other = users.save(new User("dash-other@example.com", "unused-hash")).getId();
        accounts.create(owner, new AccountRequest("Bank", AccountType.BANK, BigDecimal.TEN));

        mockMvc.perform(get("/api/v1/dashboard?month=2027-01")
                        .with(jwt().jwt(t -> t.subject(String.valueOf(other)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accounts").isEmpty())
                .andExpect(jsonPath("$.totalExpense").value(0));
    }
}
