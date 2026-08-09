package com.AlgoRhythmTech.codehub.auth;


import com.AlgoRhythmTech.codehub.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    void registerCreatesUserWithHashedPassword() throws Exception {

        String requestJson = """
                {
                    "username": "gopal",
                    "email": "gopal@example.com",
                    "password": "Password123!",
                    "confirmPassword": "Password123!",
                    "displayName": "Gopal"
                }
                """;

        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestJson)
                )
                .andExpect(status().isOk());

        var user = userRepository
                .findByUsername("gopal")
                .orElseThrow();

        assertNotNull(user.getId());
        assertTrue(user.getEmail().equals("gopal@example.com"));
        assertTrue(user.getDisplayName().equals("Gopal"));

        assertNotEquals(
                "Password123!",
                user.getPasswordHash()
        );

        assertTrue(
                passwordEncoder.matches(
                        "Password123!",
                        user.getPasswordHash()
                )
        );
    }
    @Test
    void registrationRejectsDuplicateUsername() throws Exception {

        String firstRequest = """
            {
                "username": "gopal",
                "email": "first@example.com",
                "password": "Password123!",
                "confirmPassword": "Password123!",
                "displayName": "Gopal"
            }
            """;

        String secondRequest = """
            {
                "username": "gopal",
                "email": "second@example.com",
                "password": "Password123!",
                "confirmPassword": "Password123!",
                "displayName": "Another Gopal"
            }
            """;

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstRequest)
        ).andExpect(status().isOk());

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondRequest)
        ).andExpect(status().isBadRequest());
    }
    @Test
    void registrationRejectsDuplicateEmail() throws Exception {

        String firstRequest = """
            {
                "username": "gopal1",
                "email": "gopal@example.com",
                "password": "Password123!",
                "confirmPassword": "Password123!",
                "displayName": "Gopal One"
            }
            """;

        String secondRequest = """
            {
                "username": "gopal2",
                "email": "gopal@example.com",
                "password": "Password123!",
                "confirmPassword": "Password123!",
                "displayName": "Gopal Two"
            }
            """;

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstRequest)
        ).andExpect(status().isOk());

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondRequest)
        ).andExpect(status().isBadRequest());
    }
    @Test
    void registrationRejectsPasswordMismatch() throws Exception {

        String requestJson = """
            {
                "username": "gopal",
                "email": "gopal@example.com",
                "password": "Password123!",
                "confirmPassword": "DifferentPassword123!",
                "displayName": "Gopal"
            }
            """;

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
        ).andExpect(status().isBadRequest());

        assertTrue(
                userRepository.findByUsername("gopal").isEmpty()
        );
    }
    @Test
    void loginSucceedsWithValidCredentials() throws Exception {

        String registerRequest = """
            {
                "username": "gopal",
                "email": "gopal@example.com",
                "password": "Password123!",
                "confirmPassword": "Password123!",
                "displayName": "Gopal"
            }
            """;

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerRequest)
        ).andExpect(status().isOk());

        String loginRequest = """
            {
                "usernameOrEmail": "gopal",
                "password": "Password123!",
                "rememberMe": false
            }
            """;

        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest)
        ).andExpect(status().isOk());
    }
    @Test
    void loginSucceedsWithValidEmail() throws Exception {

        String registerRequest = """
            {
                "username": "gopal",
                "email": "gopal@example.com",
                "password": "Password123!",
                "confirmPassword": "Password123!",
                "displayName": "Gopal"
            }
            """;

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerRequest)
        ).andExpect(status().isOk());

        String loginRequest = """
            {
                "usernameOrEmail": "gopal@example.com",
                "password": "Password123!",
                "rememberMe": false
            }
            """;

        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest)
        ).andExpect(status().isOk());
    }
    @Test
    void loginRejectsInvalidPassword() throws Exception {

        String registerRequest = """
            {
                "username": "gopal",
                "email": "gopal@example.com",
                "password": "Password123!",
                "confirmPassword": "Password123!",
                "displayName": "Gopal"
            }
            """;

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerRequest)
        ).andExpect(status().isOk());

        String loginRequest = """
            {
                "usernameOrEmail": "gopal",
                "password": "WrongPassword123!",
                "rememberMe": false
            }
            """;

        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest)
        ).andExpect(status().isUnauthorized());
    }
    @Test
    void authenticatedUserCanAccessMeEndpoint() throws Exception {

        String registerRequest = """
            {
                "username": "gopal",
                "email": "gopal@example.com",
                "password": "Password123!",
                "confirmPassword": "Password123!",
                "displayName": "Gopal"
            }
            """;

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerRequest)
        ).andExpect(status().isOk());

        String loginRequest = """
            {
                "usernameOrEmail": "gopal",
                "password": "Password123!",
                "rememberMe": false
            }
            """;

        var loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginRequest)
                ).andExpect(status().isOk())
                .andReturn();

        var session = loginResult.getRequest().getSession(false);

        assertNotNull(session);

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .get("/api/auth/me")
                                .session((org.springframework.mock.web.MockHttpSession) session)
                )
                .andExpect(status().isOk());
    }

    @Test
    void anonymousUserCannotAccessMeEndpoint() throws Exception {

        mockMvc.perform(
                get("/api/auth/me")
        ).andExpect(status().isUnauthorized());
    }
    @Test
    void logoutInvalidatesAuthenticatedSession() throws Exception {

        String registerRequest = """
            {
                "username": "gopal",
                "email": "gopal@example.com",
                "password": "Password123!",
                "confirmPassword": "Password123!",
                "displayName": "Gopal"
            }
            """;

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerRequest)
        ).andExpect(status().isOk());

        String loginRequest = """
            {
                "usernameOrEmail": "gopal",
                "password": "Password123!",
                "rememberMe": false
            }
            """;

        var loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginRequest)
                ).andExpect(status().isOk())
                .andReturn();

        var session = loginResult.getRequest().getSession(false);

        assertNotNull(session);

        mockMvc.perform(
                get("/api/auth/me")
                        .session(
                                (org.springframework.mock.web.MockHttpSession) session
                        )
        ).andExpect(status().isOk());

        mockMvc.perform(
                post("/api/auth/logout")
                        .session(
                                (org.springframework.mock.web.MockHttpSession) session
                        )
        ).andExpect(status().isNoContent());

        mockMvc.perform(
                get("/api/auth/me")
                        .session(
                                (org.springframework.mock.web.MockHttpSession) session
                        )
        ).andExpect(status().isUnauthorized());
    }
}