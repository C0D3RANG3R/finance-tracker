package com.example.finance.category;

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
class CategoryApiTests {

    private static final String FOOD = "{\"name\":\"Food\",\"kind\":\"EXPENSE\"}";

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository users;

    private RequestPostProcessor newUser(String email) {
        Long id = users.save(new User(email, "unused-hash")).getId();
        return jwt().jwt(token -> token.subject(String.valueOf(id)));
    }

    @Test
    void categoriesArePrivateAndKindCannotChange() throws Exception {
        RequestPostProcessor owner = newUser("cat-owner@example.com");
        RequestPostProcessor other = newUser("cat-other@example.com");
        var create = post("/api/v1/categories").with(owner)
                .contentType(MediaType.APPLICATION_JSON).content(FOOD);

        String body = mockMvc.perform(create).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        mockMvc.perform(create).andExpect(status().isConflict());
        Number id = JsonPath.read(body, "$.id");
        String url = "/api/v1/categories/" + id;

        mockMvc.perform(delete(url).with(other)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/categories").with(other))
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(put(url).with(owner).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Groceries\",\"kind\":\"INCOME\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Groceries"))
                .andExpect(jsonPath("$.kind").value("EXPENSE"));
    }
}
