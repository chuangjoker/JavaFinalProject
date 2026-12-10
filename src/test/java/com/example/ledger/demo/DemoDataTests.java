package com.example.ledger.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** Starts the app with the demo profile (on an in-memory database) and checks what a presenter would see. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo-zh")
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:demo;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
class DemoDataTests {

    private static final String PASSWORD = "demo12345";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private DemoDataLoader loader;

    private MockHttpSession login(String email) throws Exception {
        return (MockHttpSession) mockMvc.perform(formLogin("/login").user("email", email).password(PASSWORD))
                .andExpect(authenticated())
                .andReturn().getRequest().getSession(false);
    }

    private long groupId(String name) {
        return jdbc.queryForObject("select id from expense_group where name = ?", Long.class, name);
    }

    @Test
    void thethreeDemoAccountsCanLogIn() throws Exception {
        login("alice@demo.com");
        login("bob@demo.com");
        login("carol@demo.com");
    }

    @Test
    void theTravelGroupHasAllThreeSplitTypesAndAPartialRepayment() throws Exception {
        MockHttpSession alice = login("alice@demo.com");

        mockMvc.perform(get("/groups/" + groupId("旅行團")).session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("民宿")))
                .andExpect(content().string(containsString("晚餐")))
                .andExpect(content().string(containsString("租車")))
                .andExpect(content().string(containsString("路邊攤")))
                .andExpect(content().string(containsString("平均分攤")))
                .andExpect(content().string(containsString("指定金額")))
                .andExpect(content().string(containsString("百分比")))
                .andExpect(content().string(containsString("Bob 還款給 Alice NT$ 500")));
    }

    @Test
    void theTravelGroupBalancesAreWorkedOutFromTheExpenses() throws Exception {
        MockHttpSession alice = login("alice@demo.com");

        mockMvc.perform(get("/groups/" + groupId("旅行團")).session(alice))
                .andExpect(content().string(containsString("Bob 欠 Alice")))
                .andExpect(content().string(containsString("NT$ 733")))
                .andExpect(content().string(containsString("Carol 欠 Alice")))
                .andExpect(content().string(containsString("NT$ 533")))
                .andExpect(content().string(containsString("Bob 欠 Carol")))
                .andExpect(content().string(containsString("NT$ 500")));
    }

    @Test
    void theHouseholdGroupHasGeneratedRentAndRecurringTemplates() throws Exception {
        MockHttpSession alice = login("alice@demo.com");
        long household = groupId("我們的家");

        mockMvc.perform(get("/groups/" + household).session(alice))
                .andExpect(content().string(containsString("房租")))
                .andExpect(content().string(containsString("網路費")));
        mockMvc.perform(get("/groups/" + household + "/recurring").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("每月 5 日")))
                .andExpect(content().string(containsString("每月 15 日")));
    }

    @Test
    void aliceHasPersonalEntriesAndAMonthlyReport() throws Exception {
        MockHttpSession alice = login("alice@demo.com");

        mockMvc.perform(get("/reports").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("薪水")))
                .andExpect(content().string(containsString("餐飲")))
                .andExpect(content().string(containsString("分帳")));
    }

    @Test
    void loadingTwiceDoesNotDuplicateAnything() {
        long usersBefore = jdbc.queryForObject("select count(*) from users", Long.class);
        long expensesBefore = jdbc.queryForObject("select count(*) from shared_expense", Long.class);

        loader.run(null);

        assertThat(jdbc.queryForObject("select count(*) from users", Long.class)).isEqualTo(usersBefore);
        assertThat(jdbc.queryForObject("select count(*) from shared_expense", Long.class)).isEqualTo(expensesBefore);
        assertThat(usersBefore).isEqualTo(3);
    }
}
