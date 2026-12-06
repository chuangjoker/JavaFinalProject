package com.example.ledger.report;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ledger.support.AbstractWebTest;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

class MonthlyReportTests extends AbstractWebTest {

    private long categoryId(MockHttpSession session, String name) throws Exception {
        mockMvc.perform(post("/categories").with(csrf()).session(session).param("name", name));
        return jdbc.queryForObject("select id from category where name = ?", Long.class, name);
    }

    private void addEntry(MockHttpSession session, long categoryId, String date, String type, String amount,
                          String note) throws Exception {
        mockMvc.perform(post("/entries").with(csrf()).session(session)
                .param("date", date).param("type", type).param("amount", amount)
                .param("categoryId", String.valueOf(categoryId)).param("note", note));
    }

    @Test
    void onlyEntriesOfTheChosenMonthAreCounted() throws Exception {
        MockHttpSession alice = login("alice@test.com");
        long food = categoryId(alice, "餐飲");
        addEntry(alice, food, "2026-11-30", "EXPENSE", "1", "last-day-of-november");
        addEntry(alice, food, "2026-12-01", "EXPENSE", "100", "first-day");
        addEntry(alice, food, "2026-12-31", "EXPENSE", "20", "last-day");
        addEntry(alice, food, "2027-01-01", "EXPENSE", "5000", "new-year");

        mockMvc.perform(get("/reports").param("month", "2026-12").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("2026-12")))
                .andExpect(content().string(containsString("餐飲")))
                .andExpect(content().string(containsString("120")))
                .andExpect(content().string(not(containsString("5000"))));
    }

    @Test
    void theMonthShowsAPieChartOfSpendingPerCategory() throws Exception {
        MockHttpSession alice = login("alice@test.com");
        addEntry(alice, categoryId(alice, "餐飲"), "2026-12-01", "EXPENSE", "300", "lunch");
        addEntry(alice, categoryId(alice, "交通"), "2026-12-02", "EXPENSE", "100", "bus");
        addEntry(alice, categoryId(alice, "薪水"), "2026-12-03", "INCOME", "50000", "pay");

        mockMvc.perform(get("/reports").param("month", "2026-12").session(alice))
                .andExpect(content().string(containsString("id=\"expenseChart\"")))
                .andExpect(content().string(containsString("/webjars/chart.js/4.5.1/dist/chart.umd.min.js")))
                // Thymeleaf escapes non-ASCII characters in JSON; categories come sorted by name: 交通, 餐飲.
                .andExpect(content().string(containsString("[\"\\u4EA4\\u901A\",\"\\u9910\\u98F2\"]")))
                .andExpect(content().string(containsString("[100,300]")));
    }

    @Test
    void aMonthWithoutSpendingHasNoChart() throws Exception {
        MockHttpSession alice = login("alice@test.com");
        addEntry(alice, categoryId(alice, "薪水"), "2026-12-03", "INCOME", "50000", "pay");

        mockMvc.perform(get("/reports").param("month", "2026-12").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("expenseChart"))))
                .andExpect(content().string(not(containsString("chart.umd"))));
    }

    @Test
    void otherUsersEntriesAreNotIncluded() throws Exception {
        MockHttpSession alice = login("alice@test.com");
        MockHttpSession bob = login("bob@test.com");
        long bobsCategory = categoryId(bob, "秘密分類");
        addEntry(bob, bobsCategory, "2026-12-05", "EXPENSE", "777", "bob");

        mockMvc.perform(get("/reports").param("month", "2026-12").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("秘密分類"))))
                .andExpect(content().string(not(containsString("777"))));
    }

    @Test
    void myShareOfASharedExpenseCountsUnderSplit() throws Exception {
        MockHttpSession alice = login("alice@test.com");
        MockHttpSession bob = login("bob@test.com");
        long aliceId = jdbc.queryForObject("select id from users where email = 'alice@test.com'", Long.class);
        long bobId = jdbc.queryForObject("select id from users where email = 'bob@test.com'", Long.class);
        mockMvc.perform(post("/groups").with(csrf()).session(alice).param("name", "旅行團"));
        long groupId = jdbc.queryForObject("select id from expense_group", Long.class);
        String code = jdbc.queryForObject("select invite_code from expense_group", String.class);
        mockMvc.perform(post("/groups/join").with(csrf()).session(bob).param("code", code));
        // Alice pays 101 for both of them: her own share is 51, Bob's is 50.
        mockMvc.perform(post("/groups/" + groupId + "/expenses").with(csrf()).session(alice)
                .param("description", "民宿").param("date", "2026-12-10").param("amount", "101")
                .param("payerId", String.valueOf(aliceId)).param("splitType", "EQUAL")
                .param("participantIds", String.valueOf(aliceId), String.valueOf(bobId)));
        // A shared expense from another month must not count.
        mockMvc.perform(post("/groups/" + groupId + "/expenses").with(csrf()).session(alice)
                .param("description", "十一月").param("date", "2026-11-10").param("amount", "9000")
                .param("payerId", String.valueOf(aliceId)).param("splitType", "EQUAL")
                .param("participantIds", String.valueOf(aliceId), String.valueOf(bobId)));

        mockMvc.perform(get("/reports").param("month", "2026-12").session(alice))
                .andExpect(content().string(containsString("分帳")))
                .andExpect(content().string(containsString("51")))
                .andExpect(content().string(not(containsString("4500"))));
        mockMvc.perform(get("/reports").param("month", "2026-12").session(bob))
                .andExpect(content().string(containsString("50")))
                .andExpect(content().string(not(containsString("101"))));
    }

    @Test
    void withoutAMonthTheCurrentMonthIsShown() throws Exception {
        MockHttpSession alice = login("alice@test.com");

        mockMvc.perform(get("/reports").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(YearMonth.now().toString())));
    }

    @Test
    void aBrokenMonthFallsBackToTheCurrentMonth() throws Exception {
        MockHttpSession alice = login("alice@test.com");

        mockMvc.perform(get("/reports").param("month", "abc").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(YearMonth.now().toString())));
    }

    @Test
    void anonymousVisitorsAreSentToLogin() throws Exception {
        mockMvc.perform(get("/reports")).andExpect(status().is3xxRedirection());
    }
}
