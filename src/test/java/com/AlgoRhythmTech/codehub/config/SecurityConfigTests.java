package com.AlgoRhythmTech.codehub.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithAnonymousUser
    void anonymousUserCannotAccessProtectedEndpoint() throws Exception {

        mockMvc.perform(get("/api/protected-test"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void postRequestWithoutCsrfTokenIsRejected() throws Exception {
        mockMvc.perform(post("/api/protected-test"))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginEndpointIsNotRejectedByCsrf() throws Exception {
        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType("application/json")
                                .content("""
                                    {
                                        "usernameOrEmail": "testuser",
                                        "password": "wrongpassword",
                                        "rememberMe": false
                                    }
                                    """)
                )
                .andExpect(status().isUnauthorized());
    }
}