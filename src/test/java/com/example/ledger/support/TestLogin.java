package com.example.ledger.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

/** Registers a user through the real HTTP endpoints and returns a logged-in session. */
public final class TestLogin {

    public static final String PASSWORD = "password123";

    private TestLogin() {
    }

    public static MockHttpSession registerAndLogin(MockMvc mockMvc, String email) throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                .param("email", email)
                .param("password", PASSWORD)
                .param("displayName", email));
        return (MockHttpSession) mockMvc.perform(formLogin("/login").user("email", email).password(PASSWORD))
                .andReturn().getRequest().getSession(false);
    }
}
