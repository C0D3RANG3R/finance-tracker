package com.example.finance.account;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class AccountApiTests {

    private static final String BODY =
            "{\"name\":\"Salary\",\"type\":\"BANK\",\"openingBalance\":1500.50}";

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository users;

    private RequestPostProcessor newUser(String email) {
        Long id = users.save(new User(email, "unused-hash")).getId();
        return jwt().jwt(token -> token.subject(String.valueOf(id)));
    }

    @Test
    void anotherUserCannotSeeOrChangeMyAccount() throws Exception {
        RequestPostProcessor owner = newUser("owner@example.com");
        RequestPostProcessor other = newUser("other@example.com");

        String created = mockMvc.perform(post("/api/v1/accounts").with(owner)
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(created, "$.id");
        String url = "/api/v1/accounts/" + id;

        mockMvc.perform(get(url).with(other)).andExpect(status().isNotFound());
        mockMvc.perform(put(url).with(other).contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("Salary", "Changed")))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete(url).with(other)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/accounts").with(other))
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(get(url).with(owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Salary"));
        mockMvc.perform(delete(url).with(owner)).andExpect(status().isNoContent());
    }

    @Test
    void rejectsDuplicateNamesBadInputAndAnonymousCalls() throws Exception {
        RequestPostProcessor user = newUser("dup@example.com");
        var request = post("/api/v1/accounts").with(user)
                .contentType(MediaType.APPLICATION_JSON).content(BODY);

        mockMvc.perform(request).andExpect(status().isCreated());
        mockMvc.perform(request).andExpect(status().isConflict());
        mockMvc.perform(post("/api/v1/accounts").with(user)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/accounts")).andExpect(status().isUnauthorized());
    }
}
