package com.example.ledger.recurring;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ledger.support.AbstractWebTest;
import com.example.ledger.support.FixedClockConfig;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@Import(FixedClockConfig.class)
class RecurringExpenseTests extends AbstractWebTest {

    @Autowired
    private RecurringExpenseService recurringService;

    private MockHttpSession alice;
    private MockHttpSession bob;
    private long aliceId;
    private long bobId;
    private long householdId;

    @BeforeEach
    void setUp() throws Exception {
        alice = login("alice@test.com");
        bob = login("bob@test.com");
        aliceId = userId("alice@test.com");
        bobId = userId("bob@test.com");
        mockMvc.perform(post("/groups").with(csrf()).session(alice).param("name", "我們的家").param("household", "true"));
        householdId = jdbc.queryForObject("select id from expense_group where name = '我們的家'", Long.class);
        String code = jdbc.queryForObject("select invite_code from expense_group", String.class);
        mockMvc.perform(post("/groups/join").with(csrf()).session(bob).param("code", code));
    }

    private long userId(String email) {
        return jdbc.queryForObject("select id from users where email = ?", Long.class, email);
    }

    private MockHttpServletRequestBuilder templateRequest(String url, MockHttpSession session, String amount,
                                                          String day) {
        return templateRequest(url, session, amount, day, "2026-10-01");
    }

    private MockHttpServletRequestBuilder templateRequest(String url, MockHttpSession session, String amount,
                                                          String day, String startDate) {
        return post(url).with(csrf()).session(session)
                .param("description", "房租")
                .param("date", startDate)
                .param("dayOfMonth", day)
                .param("amount", amount)
                .param("payerId", String.valueOf(aliceId))
                .param("splitType", "EQUAL")
                .param("participantIds", String.valueOf(aliceId), String.valueOf(bobId));
    }

    private ResultActions createTemplate(MockHttpSession session, long groupId, String amount, String day)
            throws Exception {
        return mockMvc.perform(templateRequest("/groups/" + groupId + "/recurring", session, amount, day));
    }

    private long templateId() {
        return jdbc.queryForObject("select id from recurring_expense", Long.class);
    }

    private long count(String table) {
        return jdbc.queryForObject("select count(*) from " + table, Long.class);
    }

    @Test
    void aCreatedTemplateAppearsInTheList() throws Exception {
        createTemplate(alice, householdId, "15000", "5")
                .andExpect(redirectedUrl("/groups/" + householdId + "/recurring"));

        mockMvc.perform(get("/groups/" + householdId + "/recurring").session(bob))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("房租")))
                .andExpect(content().string(containsString("15000")))
                .andExpect(content().string(containsString("每月 5 日")));
    }

    @Test
    void onlyHouseholdGroupsCanHaveRecurringExpenses() throws Exception {
        mockMvc.perform(post("/groups").with(csrf()).session(alice).param("name", "旅行團"));
        long plainId = jdbc.queryForObject("select id from expense_group where name = '旅行團'", Long.class);

        createTemplate(alice, plainId, "15000", "5").andExpect(status().isNotFound());
        mockMvc.perform(get("/groups/" + plainId + "/recurring").session(alice)).andExpect(status().isNotFound());

        assertThat(count("recurring_expense")).isZero();
    }

    @Test
    void nonMembersCannotSeeOrCreateTemplates() throws Exception {
        MockHttpSession dave = login("dave@test.com");

        mockMvc.perform(get("/groups/" + householdId + "/recurring").session(dave)).andExpect(status().isNotFound());
        createTemplate(dave, householdId, "15000", "5").andExpect(status().isNotFound());
    }

    @Test
    void invalidTemplatesAreRejected() throws Exception {
        createTemplate(alice, householdId, "15000", "0").andExpect(status().isOk());
        createTemplate(alice, householdId, "15000", "32").andExpect(status().isOk());
        createTemplate(alice, householdId, "0", "5").andExpect(status().isOk());
        mockMvc.perform(post("/groups/" + householdId + "/recurring").with(csrf()).session(alice)
                        .param("description", "房租").param("date", "2026-10-01").param("dayOfMonth", "5")
                        .param("amount", "15000").param("payerId", String.valueOf(aliceId))
                        .param("splitType", "EXACT")
                        .param("participantIds", String.valueOf(aliceId), String.valueOf(bobId))
                        .param("values[" + aliceId + "]", "7000").param("values[" + bobId + "]", "7000"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("分攤設定不正確")));

        assertThat(count("recurring_expense")).isZero();
    }

    @Test
    void dueMonthsBecomeSharedExpensesAndCatchUpAfterDowntime() throws Exception {
        createTemplate(alice, householdId, "15000", "5");

        recurringService.generateDue(LocalDate.of(2026, 12, 10));

        assertThat(jdbc.queryForList("select date from shared_expense order by date", LocalDate.class))
                .containsExactly(LocalDate.of(2026, 10, 5), LocalDate.of(2026, 11, 5), LocalDate.of(2026, 12, 5));
        assertThat(jdbc.queryForList("select amount from expense_share", Long.class)).hasSize(6).containsOnly(7500L);
    }

    @Test
    void runningTheGeneratorAgainDoesNotCreateDuplicates() throws Exception {
        createTemplate(alice, householdId, "15000", "5");

        recurringService.generateDue(LocalDate.of(2026, 12, 10));
        recurringService.generateDue(LocalDate.of(2026, 12, 10));
        assertThat(count("shared_expense")).isEqualTo(3);

        recurringService.generateDue(LocalDate.of(2027, 1, 6));
        assertThat(count("shared_expense")).isEqualTo(4);
    }

    @Test
    void generatedExpensesCountInTheBalances() throws Exception {
        createTemplate(alice, householdId, "15000", "5");

        recurringService.generateDue(LocalDate.of(2026, 12, 10));

        mockMvc.perform(get("/groups/" + householdId).session(bob))
                .andExpect(content().string(containsString("bob@test.com 欠 alice@test.com")))
                .andExpect(content().string(containsString("NT$ 22500")));
    }

    @Test
    void editingATemplateOnlyAffectsFutureMonths() throws Exception {
        createTemplate(alice, householdId, "15000", "5");
        recurringService.generateDue(LocalDate.of(2026, 12, 10));

        mockMvc.perform(templateRequest("/groups/" + householdId + "/recurring/" + templateId(), alice, "20000", "5"))
                .andExpect(redirectedUrl("/groups/" + householdId + "/recurring"));
        recurringService.generateDue(LocalDate.of(2027, 1, 6));

        assertThat(jdbc.queryForList("select total_amount from shared_expense order by date", Long.class))
                .containsExactly(15000L, 15000L, 15000L, 20000L);
    }

    @Test
    void aDeletedTemplateStopsGenerating() throws Exception {
        createTemplate(alice, householdId, "15000", "5");

        mockMvc.perform(post("/groups/" + householdId + "/recurring/" + templateId() + "/delete")
                        .with(csrf()).session(alice))
                .andExpect(redirectedUrl("/groups/" + householdId + "/recurring"));
        recurringService.generateDue(LocalDate.of(2027, 1, 6));

        assertThat(count("recurring_expense")).isZero();
        // Only the three expenses made when the template was created; January was never generated.
        assertThat(count("shared_expense")).isEqualTo(3);
    }

    @Test
    void onlyTheCreatorOrThePayerCanEditOrDelete() throws Exception {
        createTemplate(alice, householdId, "15000", "5");
        String url = "/groups/" + householdId + "/recurring/" + templateId();

        // Bob is a member but neither the creator nor the payer.
        mockMvc.perform(templateRequest(url, bob, "1", "5")).andExpect(status().isForbidden());
        mockMvc.perform(post(url + "/delete").with(csrf()).session(bob)).andExpect(status().isForbidden());
        mockMvc.perform(get(url + "/edit").session(bob)).andExpect(status().isForbidden());

        assertThat(count("recurring_expense")).isEqualTo(1);
    }

    @Test
    void theEditFormShowsTheCurrentValues() throws Exception {
        createTemplate(alice, householdId, "15000", "5");

        mockMvc.perform(get("/groups/" + householdId + "/recurring/" + templateId() + "/edit").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("房租")))
                .andExpect(content().string(containsString("15000")));
        assertThat(List.of(aliceId, bobId)).hasSize(2);
    }

    @Test
    void creatingATemplateImmediatelyGeneratesTheExpensesThatAreAlreadyDue() throws Exception {
        // "Today" is pinned to 2026-12-10, so October, November and December are all overdue.
        createTemplate(alice, householdId, "15000", "5");

        assertThat(jdbc.queryForList("select date from shared_expense order by date", LocalDate.class))
                .containsExactly(LocalDate.of(2026, 10, 5), LocalDate.of(2026, 11, 5), LocalDate.of(2026, 12, 5));
    }

    @Test
    void aTemplateStartingInTheFutureGeneratesNothingYet() throws Exception {
        mockMvc.perform(templateRequest("/groups/" + householdId + "/recurring", alice, "15000", "5", "2027-03-01"));

        assertThat(count("recurring_expense")).isEqualTo(1);
        assertThat(count("shared_expense")).isZero();
    }
}
