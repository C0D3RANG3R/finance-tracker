package com.example.finance.budget;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.finance.TestcontainersConfig;
import com.example.finance.auth.User;
import com.example.finance.auth.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
class BudgetApiTests {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository users;

    private RequestPostProcessor newUser(String email) {
        Long id = users.save(new User(email, "unused-hash")).getId();
        return jwt().jwt(token -> token.subject(String.valueOf(id)));
    }

    private Number create(RequestPostProcessor user, String path, String json) throws Exception {
        String body = mockMvc.perform(post("/api/v1/" + path).with(user)
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    @Test
    void countsOnlyThisMonthsSpendingAndStaysPrivate() throws Exception {
        RequestPostProcessor owner = newUser("budget-owner@example.com");
        RequestPostProcessor other = newUser("budget-other@example.com");
        Number account = create(owner, "accounts",
                "{\"name\":\"Cash\",\"type\":\"CASH\",\"openingBalance\":0}");
        Number category = create(owner, "categories", "{\"name\":\"Food\",\"kind\":\"EXPENSE\"}");
        Number budget = create(owner, "budgets",
                "{\"categoryId\":%s,\"month\":\"2027-01\",\"limitAmount\":500}".formatted(category));
        String txn = "{\"accountId\":%s,\"categoryId\":%s,\"amount\":%d,\"txnDate\":\"%s\"}";
        create(owner, "transactions", txn.formatted(account, category, 600, "2027-01-31"));
        create(owner, "transactions", txn.formatted(account, category, 900, "2027-02-01"));

        mockMvc.perform(get("/api/v1/budgets?month=2027-01").with(owner))
                .andExpect(jsonPath("$[0].spent").value(600.0))
                .andExpect(jsonPath("$[0].exceeded").value(true));
        mockMvc.perform(get("/api/v1/budgets?month=2027-01").with(other))
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(delete("/api/v1/budgets/" + budget).with(other))
                .andExpect(status().isNotFound());
    }
}
