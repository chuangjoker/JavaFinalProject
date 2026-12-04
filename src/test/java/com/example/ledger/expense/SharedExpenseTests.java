package com.example.ledger.expense;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class SharedExpenseTests extends AbstractWebTest {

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
    }

    private long userId(String email) {
        return jdbc.queryForObject("select id from users where email = ?", Long.class, email);
    }

    private MockHttpServletRequestBuilder expenseRequest(String url, MockHttpSession session, long payer,
                                                         String amount, String splitType) {
        return post(url).with(csrf()).session(session)
                .param("description", "晚餐")
                .param("date", "2026-12-01")
                .param("amount", amount)
                .param("payerId", String.valueOf(payer))
                .param("splitType", splitType);
    }

    private ResultActions createExpense(MockHttpSession session, long payer, String amount, String splitType,
                                        long[] participants, String... values) throws Exception {
        MockHttpServletRequestBuilder request = expenseRequest("/groups/" + groupId + "/expenses", session, payer,
                amount, splitType);
        for (long participant : participants) {
            request.param("participantIds", String.valueOf(participant));
        }
        for (int i = 0; i < values.length; i++) {
            request.param("values[" + participants[i] + "]", values[i]);
        }
        return mockMvc.perform(request);
    }

    private List<Long> storedShares() {
        return jdbc.queryForList("select amount from expense_share order by member_id", Long.class);
    }

    private long expenseCount() {
        return jdbc.queryForObject("select count(*) from shared_expense", Long.class);
    }

    @Test
    void equalSplitGivesTheLeftoverToTheFirstMember() throws Exception {
        createExpense(alice, aliceId, "100", "EQUAL", new long[] {aliceId, bobId, carolId})
                .andExpect(redirectedUrl("/groups/" + groupId));

        assertThat(storedShares()).containsExactly(34L, 33L, 33L);
        mockMvc.perform(get("/groups/" + groupId).session(bob))
                .andExpect(content().string(containsString("晚餐")))
                .andExpect(content().string(containsString("alice@test.com")));
    }

    @Test
    void exactSplitStoresTheGivenAmounts() throws Exception {
        createExpense(alice, aliceId, "1000", "EXACT", new long[] {aliceId, bobId, carolId}, "500", "300", "200")
                .andExpect(redirectedUrl("/groups/" + groupId));

        assertThat(storedShares()).containsExactly(500L, 300L, 200L);
    }

    @Test
    void exactSplitThatDoesNotAddUpIsRejected() throws Exception {
        createExpense(alice, aliceId, "1000", "EXACT", new long[] {aliceId, bobId}, "500", "400")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("分攤設定不正確")));

        assertThat(expenseCount()).isZero();
    }

    @Test
    void percentageSplitStoresTheComputedShares() throws Exception {
        createExpense(alice, aliceId, "1000", "PERCENTAGE", new long[] {aliceId, bobId, carolId}, "50", "30", "20")
                .andExpect(redirectedUrl("/groups/" + groupId));

        assertThat(storedShares()).containsExactly(500L, 300L, 200L);
    }

    @Test
    void percentageSplitThatIsNot100IsRejected() throws Exception {
        createExpense(alice, aliceId, "1000", "PERCENTAGE", new long[] {aliceId, bobId}, "50", "30")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("分攤設定不正確")));

        assertThat(expenseCount()).isZero();
    }

    @Test
    void onlyAParticipantSelectionMakesTheSplit() throws Exception {
        createExpense(alice, aliceId, "90", "EQUAL", new long[] {aliceId, bobId});

        assertThat(storedShares()).containsExactly(45L, 45L);
    }

    @Test
    void payerAndParticipantsMustBeGroupMembers() throws Exception {
        MockHttpSession dave = login("dave@test.com");
        long daveId = userId("dave@test.com");

        createExpense(alice, daveId, "100", "EQUAL", new long[] {aliceId, bobId})
                .andExpect(status().isOk()).andExpect(content().string(containsString("必須是群組成員")));
        createExpense(alice, aliceId, "100", "EQUAL", new long[] {aliceId, daveId})
                .andExpect(status().isOk()).andExpect(content().string(containsString("必須是群組成員")));

        assertThat(expenseCount()).isZero();
        assertThat(dave).isNotNull();
    }

    @Test
    void onlyTheCreatorOrThePayerCanEditOrDelete() throws Exception {
        createExpense(bob, carolId, "100", "EQUAL", new long[] {aliceId, bobId, carolId});
        long expenseId = jdbc.queryForObject("select id from shared_expense", Long.class);
        String url = "/groups/" + groupId + "/expenses/" + expenseId;

        // alice belongs to the group but is neither the creator (bob) nor the payer (carol).
        mockMvc.perform(expenseRequest(url, alice, carolId, "60", "EQUAL")
                        .param("participantIds", String.valueOf(aliceId)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post(url + "/delete").with(csrf()).session(alice)).andExpect(status().isForbidden());
        assertThat(expenseCount()).isEqualTo(1);

        mockMvc.perform(expenseRequest(url, carol, carolId, "60", "EQUAL")
                        .param("participantIds", String.valueOf(aliceId)))
                .andExpect(redirectedUrl("/groups/" + groupId));
        mockMvc.perform(post(url + "/delete").with(csrf()).session(bob))
                .andExpect(redirectedUrl("/groups/" + groupId));
        assertThat(expenseCount()).isZero();
    }

    @Test
    void editingRecomputesTheShares() throws Exception {
        createExpense(alice, aliceId, "100", "EQUAL", new long[] {aliceId, bobId, carolId});
        long expenseId = jdbc.queryForObject("select id from shared_expense", Long.class);

        mockMvc.perform(expenseRequest("/groups/" + groupId + "/expenses/" + expenseId, alice, aliceId, "1000",
                        "EXACT")
                        .param("participantIds", String.valueOf(aliceId), String.valueOf(bobId))
                        .param("values[" + aliceId + "]", "700")
                        .param("values[" + bobId + "]", "300"))
                .andExpect(redirectedUrl("/groups/" + groupId));

        assertThat(storedShares()).containsExactly(700L, 300L);
    }

    @Test
    void editFormShowsTheCurrentValues() throws Exception {
        createExpense(alice, aliceId, "1000", "EXACT", new long[] {aliceId, bobId}, "600", "400");
        long expenseId = jdbc.queryForObject("select id from shared_expense", Long.class);

        mockMvc.perform(get("/groups/" + groupId + "/expenses/" + expenseId + "/edit").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("晚餐")))
                .andExpect(content().string(containsString("600")));
    }

    @Test
    void nonMembersCannotSeeOrChangeAnything() throws Exception {
        MockHttpSession dave = login("dave@test.com");
        createExpense(alice, aliceId, "100", "EQUAL", new long[] {aliceId, bobId});
        long expenseId = jdbc.queryForObject("select id from shared_expense", Long.class);
        String base = "/groups/" + groupId + "/expenses";

        mockMvc.perform(get(base + "/new").session(dave)).andExpect(status().isNotFound());
        mockMvc.perform(get(base + "/" + expenseId + "/edit").session(dave)).andExpect(status().isNotFound());
        mockMvc.perform(post(base + "/" + expenseId + "/delete").with(csrf()).session(dave))
                .andExpect(status().isNotFound());
        createExpense(dave, userId("dave@test.com"), "100", "EQUAL", new long[] {userId("dave@test.com")})
                .andExpect(status().isNotFound());

        assertThat(expenseCount()).isEqualTo(1);
    }
}
