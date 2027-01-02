package com.example.finance.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.finance.TestcontainersConfig;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
class LoginApiTests {

    @Autowired MockMvc mockMvc;

    private ResultActions send(String path, String email, String password) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/" + path)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)));
    }

    @Test
    void tokenGivesAccessToOwnProfileOnly() throws Exception {
        send("register", "first@example.com", "made-up-password").andExpect(status().isCreated());
        send("register", "second@example.com", "made-up-password").andExpect(status().isCreated());
        String body = send("login", "second@example.com", "made-up-password")
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.accessToken");

        mockMvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("second@example.com"));

        mockMvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + token + "tampered"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsMissingTokenAndWrongPassword() throws Exception {
        mockMvc.perform(get("/api/v1/me")).andExpect(status().isUnauthorized());
        send("login", "nobody@example.com", "made-up-password").andExpect(status().isUnauthorized());
    }

    @Test
    void returns429AfterFiveFailedLogins() throws Exception {
        send("register", "locked@example.com", "made-up-password").andExpect(status().isCreated());
        for (int i = 0; i < 5; i++) {
            send("login", "locked@example.com", "wrong-password").andExpect(status().isUnauthorized());
        }
        // Even the right password is refused until the window ends
        send("login", "locked@example.com", "made-up-password")
                .andExpect(status().isTooManyRequests());
    }
}
