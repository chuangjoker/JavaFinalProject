package com.example.ledger;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ledger.support.AbstractWebTest;
import com.example.ledger.support.TestLogin;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

class HomePageTests extends AbstractWebTest {

    private MockHttpSession registerAndLogin(String email, String displayName) throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                .param("email", email).param("password", TestLogin.PASSWORD).param("displayName", displayName));
        return (MockHttpSession) mockMvc.perform(formLogin("/login").user("email", email)
                .password(TestLogin.PASSWORD)).andReturn().getRequest().getSession(false);
    }

    @Test
    void homePageIsServedToLoggedInUserWithApplicationTitle() throws Exception {
        MockHttpSession alice = login("alice@test.com");

        mockMvc.perform(get("/").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("個人記帳與分帳")));
    }

    @Test
    void homePageShowsWhoIsLoggedIn() throws Exception {
        MockHttpSession session = registerAndLogin("amy@test.com", "Amy Chen");

        mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Amy Chen")))
                .andExpect(content().string(containsString("amy@test.com")))
                .andExpect(content().string(containsString(">A</div>")));
    }

    @Test
    void homePageLinksToTheFourMainPages() throws Exception {
        MockHttpSession alice = login("alice@test.com");

        mockMvc.perform(get("/").session(alice))
                .andExpect(content().string(containsString("href=\"/entries\"")))
                .andExpect(content().string(containsString("href=\"/categories\"")))
                .andExpect(content().string(containsString("href=\"/groups\"")))
                .andExpect(content().string(containsString("href=\"/reports\"")));
    }
}
