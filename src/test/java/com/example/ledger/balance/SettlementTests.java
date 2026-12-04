package com.example.ledger.balance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ledger.support.AbstractWebTest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

class SettlementTests extends AbstractWebTest {

    private MockHttpSession alice;
    private MockHttpSession bob;
    private MockHttpSession carol;
    private long aliceId;
    private long bobId;
    private long carolId;
    private long groupId;

    @BeforeEach
    void setUp() throws Exception {
        alice = login("alice@test.com");
        bob = login("bob@test.com");
        carol = login("carol@test.com");
        aliceId = userId("alice@test.com");
        bobId = userId("bob@test.com");
        carolId = userId("carol@test.com");
        mockMvc.perform(post("/groups").with(csrf()).session(alice).param("name", "旅行團"));
        groupId = jdbc.queryForObject("select id from expense_group", Long.class);
        String code = jdbc.queryForObject("select invite_code from expense_group", String.class);
        for (MockHttpSession member : List.of(bob, carol)) {
            mockMvc.perform(post("/groups/join").with(csrf()).session(member).param("code", code));
        }
        // Alice paid 300 for dinner, split equally: Bob and Carol each owe her 100.
        mockMvc.perform(post("/groups/" + groupId + "/expenses").with(csrf()).session(alice)
                .param("description", "晚餐").param("date", "2026-12-01").param("amount", "300")
                .param("payerId", String.valueOf(aliceId)).param("splitType", "EQUAL")
                .param("participantIds", String.valueOf(aliceId), String.valueOf(bobId), String.valueOf(carolId)));
    }

    private long userId(String email) {
        return jdbc.queryForObject("select id from users where email = ?", Long.class, email);
    }

    private long settlementCount() {
        return jdbc.queryForObject("select count(*) from settlement", Long.class);
    }

    private void settle(MockHttpSession from, long toId, String amount) throws Exception {
        mockMvc.perform(post("/groups/" + groupId + "/settlements").with(csrf()).session(from)
                .param("toId", String.valueOf(toId)).param("amount", amount));
    }

    @Test
    void groupPageShowsWhoOwesWhom() throws Exception {
        mockMvc.perform(get("/groups/" + groupId).session(bob))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("bob@test.com 欠 alice@test.com")))
                .andExpect(content().string(containsString("carol@test.com 欠 alice@test.com")))
                .andExpect(content().string(containsString("NT$ 100")));
    }

    @Test
    void aSettlementReducesTheBalance() throws Exception {
        mockMvc.perform(post("/groups/" + groupId + "/settlements").with(csrf()).session(bob)
                        .param("toId", String.valueOf(aliceId)).param("amount", "100"))
                .andExpect(redirectedUrl("/groups/" + groupId));

        assertThat(settlementCount()).isEqualTo(1);
        mockMvc.perform(get("/groups/" + groupId).session(alice))
                .andExpect(content().string(not(containsString("bob@test.com 欠 alice@test.com"))))
                .andExpect(content().string(containsString("carol@test.com 欠 alice@test.com")));
    }

    @Test
    void settlementsMustBePositiveAndBetweenMembers() throws Exception {
        MockHttpSession dave = login("dave@test.com");
        long daveId = userId("dave@test.com");

        for (String badAmount : List.of("0", "-5", "abc", "")) {
            mockMvc.perform(post("/groups/" + groupId + "/settlements").with(csrf()).session(bob)
                            .param("toId", String.valueOf(aliceId)).param("amount", badAmount))
                    .andExpect(redirectedUrl("/groups/" + groupId))
                    .andExpect(flash().attributeExists("settleError"));
        }
        mockMvc.perform(post("/groups/" + groupId + "/settlements").with(csrf()).session(bob)
                        .param("toId", String.valueOf(daveId)).param("amount", "10"))
                .andExpect(flash().attributeExists("settleError"));
        mockMvc.perform(post("/groups/" + groupId + "/settlements").with(csrf()).session(bob)
                        .param("toId", String.valueOf(bobId)).param("amount", "10"))
                .andExpect(flash().attributeExists("settleError"));

        assertThat(settlementCount()).isZero();
        assertThat(dave).isNotNull();
    }

    @Test
    void deletingTheExpenseClearsTheBalance() throws Exception {
        long expenseId = jdbc.queryForObject("select id from shared_expense", Long.class);

        mockMvc.perform(post("/groups/" + groupId + "/expenses/" + expenseId + "/delete").with(csrf())
                .session(alice));

        mockMvc.perform(get("/groups/" + groupId).session(bob))
                .andExpect(content().string(not(containsString("欠"))))
                .andExpect(content().string(containsString("已結清")));
    }

    @Test
    void editingTheExpenseChangesTheBalance() throws Exception {
        long expenseId = jdbc.queryForObject("select id from shared_expense", Long.class);

        mockMvc.perform(post("/groups/" + groupId + "/expenses/" + expenseId).with(csrf()).session(alice)
                .param("description", "晚餐").param("date", "2026-12-01").param("amount", "200")
                .param("payerId", String.valueOf(aliceId)).param("splitType", "EQUAL")
                .param("participantIds", String.valueOf(aliceId), String.valueOf(bobId)));

        mockMvc.perform(get("/groups/" + groupId).session(bob))
                .andExpect(content().string(containsString("bob@test.com 欠 alice@test.com")))
                .andExpect(content().string(not(containsString("carol@test.com 欠"))))
                .andExpect(content().string(containsString("NT$ 100")));
    }

    @Test
    void nonMembersCannotSettle() throws Exception {
        MockHttpSession dave = login("dave@test.com");

        mockMvc.perform(post("/groups/" + groupId + "/settlements").with(csrf()).session(dave)
                        .param("toId", String.valueOf(aliceId)).param("amount", "10"))
                .andExpect(status().isNotFound());
    }
}
