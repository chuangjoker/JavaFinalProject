package com.example.ledger;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ledger.support.AbstractWebTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

class LanguageTests extends AbstractWebTest {

    private static final Cookie ENGLISH = new Cookie("lang", "en");

    @Test
    void theInterfaceIsTraditionalChineseByDefault() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(content().string(containsString("登入")))
                .andExpect(content().string(containsString("lang=\"zh-Hant\"")))
                .andExpect(content().string(not(containsString("Log in"))));
    }

    @Test
    void theLanguageParameterSwitchesToEnglishAndIsRemembered() throws Exception {
        mockMvc.perform(get("/login").param("lang", "en"))
                .andExpect(cookie().value("lang", "en"))
                .andExpect(content().string(containsString("Log in")))
                .andExpect(content().string(containsString("lang=\"en\"")))
                .andExpect(content().string(not(containsString("登入"))));

        mockMvc.perform(get("/register").cookie(ENGLISH))
                .andExpect(content().string(containsString("Display name")));
    }

    @Test
    void theLanguageLinkReturnsToThePageTheReaderWasOn() throws Exception {
        mockMvc.perform(get("/language").param("lang", "en")
                        .header("Referer", "http://localhost/reports?month=2026-11"))
                .andExpect(cookie().value("lang", "en"))
                .andExpect(redirectedUrl("/reports?month=2026-11"));

        mockMvc.perform(get("/language").param("lang", "zh"))
                .andExpect(cookie().value("lang", "zh"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void loggedInPagesAreInEnglishToo() throws Exception {
        MockHttpSession alice = login("alice@test.com");

        mockMvc.perform(get("/").session(alice).cookie(ENGLISH))
                .andExpect(content().string(containsString("Welcome back")))
                .andExpect(content().string(containsString("Monthly report")))
                .andExpect(content().string(containsString("Log out")));
        mockMvc.perform(get("/groups").session(alice).cookie(ENGLISH))
                .andExpect(content().string(containsString("Create a group")))
                .andExpect(content().string(containsString("You have not joined any groups yet")));
        mockMvc.perform(get("/reports").session(alice).cookie(ENGLISH))
                .andExpect(content().string(containsString("Monthly report")))
                .andExpect(content().string(containsString("Previous month")));
    }

    @Test
    void groupPageAndEnumNamesAreInEnglish() throws Exception {
        MockHttpSession alice = login("alice@test.com");
        mockMvc.perform(post("/groups").with(csrf()).session(alice).param("name", "Trip"));
        long groupId = jdbc.queryForObject("select id from expense_group", Long.class);

        mockMvc.perform(get("/groups/" + groupId).session(alice).cookie(ENGLISH))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("All settled up")))
                .andExpect(content().string(containsString("Simplify debts: off")))
                .andExpect(content().string(containsString("Add shared expense")));
        mockMvc.perform(get("/groups/" + groupId + "/expenses/new").session(alice).cookie(ENGLISH))
                .andExpect(content().string(containsString("Split equally")))
                .andExpect(content().string(containsString("Exact amounts")));
    }

    @Test
    void validationAndErrorMessagesFollowTheLanguage() throws Exception {
        MockHttpSession alice = login("alice@test.com");

        mockMvc.perform(post("/groups").with(csrf()).session(alice).cookie(ENGLISH).param("name", ""))
                .andExpect(content().string(containsString("Please enter a group name")));
        mockMvc.perform(post("/groups").with(csrf()).session(alice).param("name", ""))
                .andExpect(content().string(containsString("請輸入群組名稱")));
        mockMvc.perform(post("/groups/join").with(csrf()).session(alice).cookie(ENGLISH).param("code", "NOPE"))
                .andExpect(content().string(containsString("Invalid invite code")));
        mockMvc.perform(post("/categories").with(csrf()).session(alice).param("name", "Food"));
        mockMvc.perform(post("/categories").with(csrf()).session(alice).cookie(ENGLISH).param("name", "Food"))
                .andExpect(content().string(containsString("You already have this category")));
    }

    @Test
    void theLoginErrorIsInEnglish() throws Exception {
        mockMvc.perform(get("/login").param("error", "").cookie(ENGLISH))
                .andExpect(content().string(containsString("Wrong email or password")));
    }
}
