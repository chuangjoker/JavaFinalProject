package com.example.ledger.balance;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ledger.support.AbstractWebTest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

class SimplifyDebtsTests extends AbstractWebTest {

    private MockHttpSession alice;
    private MockHttpSession bob;
    private MockHttpSession carol;
    private MockHttpSession outsider;
    private long groupId;

    @BeforeEach
    void setUp() throws Exception {
        alice = login("alice@test.com");
        bob = login("bob@test.com");
        carol = login("carol@test.com");
        outsider = login("dave@test.com");
        mockMvc.perform(post("/groups").with(csrf()).session(alice).param("name", "旅行團"));
        groupId = jdbc.queryForObject("select id from expense_group", Long.class);
        String code = jdbc.queryForObject("select invite_code from expense_group", String.class);
        for (MockHttpSession member : List.of(bob, carol)) {
            mockMvc.perform(post("/groups/join").with(csrf()).session(member).param("code", code));
        }
        // Bob paid 100 for Alice, and Carol paid 100 for Bob: Alice owes Bob, Bob owes Carol.
        expense(bob, "bob@test.com", "alice@test.com");
        expense(carol, "carol@test.com", "bob@test.com");
    }

    private long userId(String email) {
        return jdbc.queryForObject("select id from users where email = ?", Long.class, email);
    }

    private void expense(MockHttpSession payer, String payerEmail, String participantEmail) throws Exception {
        mockMvc.perform(post("/groups/" + groupId + "/expenses").with(csrf()).session(payer)
                .param("description", "代付").param("date", "2026-12-01").param("amount", "100")
                .param("payerId", String.valueOf(userId(payerEmail))).param("splitType", "EQUAL")
                .param("participantIds", String.valueOf(userId(participantEmail))));
    }

    private void simplify(MockHttpSession who, boolean enabled) throws Exception {
        mockMvc.perform(post("/groups/" + groupId + "/simplify-debts").with(csrf()).session(who)
                .param("enabled", String.valueOf(enabled)));
    }

    @Test
    void isOffByDefaultSoTheOriginalDebtsAreShown() throws Exception {
        mockMvc.perform(get("/groups/" + groupId).session(alice))
                .andExpect(content().string(containsString("alice@test.com 欠 bob@test.com")))
                .andExpect(content().string(containsString("bob@test.com 欠 carol@test.com")));
    }

    @Test
    void turnedOnTheChainBecomesOnePayment() throws Exception {
        mockMvc.perform(post("/groups/" + groupId + "/simplify-debts").with(csrf()).session(bob)
                        .param("enabled", "true"))
                .andExpect(redirectedUrl("/groups/" + groupId));

        mockMvc.perform(get("/groups/" + groupId).session(alice))
                .andExpect(content().string(containsString("alice@test.com 欠 carol@test.com")))
                .andExpect(content().string(not(containsString("alice@test.com 欠 bob@test.com"))))
                .andExpect(content().string(not(containsString("bob@test.com 欠 carol@test.com"))));
    }

    @Test
    void turnedBackOffTheOriginalDebtsReturn() throws Exception {
        simplify(alice, true);
        simplify(alice, false);

        mockMvc.perform(get("/groups/" + groupId).session(alice))
                .andExpect(content().string(containsString("alice@test.com 欠 bob@test.com")));
    }

    @Test
    void aNonMemberCannotChangeTheSetting() throws Exception {
        mockMvc.perform(post("/groups/" + groupId + "/simplify-debts").with(csrf()).session(outsider)
                        .param("enabled", "true"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/groups/" + groupId).session(alice))
                .andExpect(content().string(containsString("alice@test.com 欠 bob@test.com")));
    }
}
