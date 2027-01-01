package com.example.finance.transaction;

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
class TransactionApiTests {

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
    void filtersAndProtectsTransactions() throws Exception {
        RequestPostProcessor owner = newUser("txn-owner@example.com");
        RequestPostProcessor other = newUser("txn-other@example.com");
        Number account = create(owner, "accounts",
                "{\"name\":\"Cash\",\"type\":\"CASH\",\"openingBalance\":0}");
        Number category = create(owner, "categories", "{\"name\":\"Food\",\"kind\":\"EXPENSE\"}");
        String json = "{\"accountId\":%s,\"categoryId\":%s,\"amount\":250,\"txnDate\":\"%s\"}";
        Number january = create(owner, "transactions", json.formatted(account, category, "2027-01-05"));
        create(owner, "transactions", json.formatted(account, category, "2026-12-20"));

        mockMvc.perform(get("/api/v1/transactions?from=2027-01-01&size=1").with(owner))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].txnDate").value("2027-01-05"));

        mockMvc.perform(get("/api/v1/transactions/" + january).with(other))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/transactions").with(other)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.formatted(account, category, "2027-01-06")))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/accounts/" + account).with(owner))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/api/v1/categories/" + category).with(owner))
                .andExpect(status().isConflict());
    }
}
