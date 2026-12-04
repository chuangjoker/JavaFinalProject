package com.example.ledger.user;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthenticationTests {

    private static final String PASSWORD = "password123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    private void register(String email) throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("email", email)
                        .param("password", PASSWORD)
                        .param("displayName", "Alice"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void registeredUserCanLogIn() throws Exception {
        register("alice@example.com");

        mockMvc.perform(formLogin("/login").user("email", "alice@example.com").password(PASSWORD))
                .andExpect(authenticated().withUsername("alice@example.com"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void registeringWithAnExistingEmailIsRejected() throws Exception {
        register("alice@example.com");

        mockMvc.perform(post("/register").with(csrf())
                        .param("email", "ALICE@example.com")
                        .param("password", PASSWORD)
                        .param("displayName", "Another Alice"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("此 Email 已被註冊")));

        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void wrongPasswordCannotLogIn() throws Exception {
        register("alice@example.com");

        mockMvc.perform(formLogin("/login").user("email", "alice@example.com").password("not-the-password"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void anonymousVisitorIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void passwordIsNotStoredInPlaintext() throws Exception {
        register("alice@example.com");

        String stored = userRepository.findByEmail("alice@example.com").orElseThrow().getPasswordHash();

        assertThat(stored).isNotEqualTo(PASSWORD).startsWith("$2");
    }
}
