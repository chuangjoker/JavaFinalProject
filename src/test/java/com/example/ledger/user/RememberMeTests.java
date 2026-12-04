package com.example.ledger.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ledger.support.AbstractWebTest;
import com.example.ledger.support.TestLogin;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

class RememberMeTests extends AbstractWebTest {

    private static final int FOURTEEN_DAYS = 14 * 24 * 60 * 60;

    @BeforeEach
    void registerAlice() throws Exception {
        login("alice@test.com");
    }

    private MvcResult logIn(boolean rememberMe) throws Exception {
        var request = post("/login").with(csrf())
                .param("email", "alice@test.com")
                .param("password", TestLogin.PASSWORD);
        if (rememberMe) {
            request.param("remember-me", "on");
        }
        return mockMvc.perform(request).andReturn();
    }

    @Test
    void theLoginPageOffersARememberMeCheckbox() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"remember-me\"")));
    }

    @Test
    void tickingRememberMeSetsAFourteenDayCookie() throws Exception {
        Cookie cookie = logIn(true).getResponse().getCookie("remember-me");

        assertThat(cookie).isNotNull();
        assertThat(cookie.getMaxAge()).isEqualTo(FOURTEEN_DAYS);
        assertThat(cookie.isHttpOnly()).isTrue();
    }

    @Test
    void withoutTickingNoCookieIsSet() throws Exception {
        assertThat(logIn(false).getResponse().getCookie("remember-me")).isNull();
    }

    @Test
    void theCookieAloneLogsYouBackInWithoutASession() throws Exception {
        Cookie cookie = logIn(true).getResponse().getCookie("remember-me");

        // A new browser session: no JSESSIONID, only the remember-me cookie.
        mockMvc.perform(get("/entries").cookie(cookie))
                .andExpect(status().isOk());
    }

    @Test
    void theCookieDoesNotContainThePassword() throws Exception {
        Cookie cookie = logIn(true).getResponse().getCookie("remember-me");

        String decoded = new String(java.util.Base64.getDecoder().decode(cookie.getValue()));
        assertThat(decoded).doesNotContain(TestLogin.PASSWORD);
    }

    @Test
    void aTamperedCookieIsRejected() throws Exception {
        Cookie cookie = logIn(true).getResponse().getCookie("remember-me");
        Cookie tampered = new Cookie("remember-me", cookie.getValue() + "x");

        mockMvc.perform(get("/entries").cookie(tampered))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void loggingOutClearsTheCookie() throws Exception {
        MvcResult result = logIn(true);
        Cookie cookie = result.getResponse().getCookie("remember-me");
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);

        Cookie cleared = mockMvc.perform(post("/logout").with(csrf()).session(session).cookie(cookie))
                .andReturn().getResponse().getCookie("remember-me");

        assertThat(cleared).isNotNull();
        assertThat(cleared.getMaxAge()).isZero();
    }
}
