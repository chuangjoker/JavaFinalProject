package com.example.ledger.personal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ledger.support.TestLogin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EntryTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PersonalEntryRepository entryRepository;

    private long createCategory(MockHttpSession session, String name) throws Exception {
        mockMvc.perform(post("/categories").with(csrf()).session(session).param("name", name));
        return categoryRepository.findAll().stream()
                .filter(c -> c.getName().equals(name))
                .findFirst().orElseThrow().getId();
    }

    private ResultActions addEntry(MockHttpSession session, long categoryId, String type, String amount, String note)
            throws Exception {
        return mockMvc.perform(post("/entries").with(csrf()).session(session)
                .param("date", "2026-12-01")
                .param("type", type)
                .param("amount", amount)
                .param("categoryId", String.valueOf(categoryId))
                .param("note", note));
    }

    @Test
    void createdEntryAppearsInTheList() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        long food = createCategory(alice, "餐飲");

        addEntry(alice, food, "EXPENSE", "120", "午餐便當").andExpect(redirectedUrl("/entries"));

        mockMvc.perform(get("/entries").session(alice))
                .andExpect(content().string(containsString("午餐便當")))
                .andExpect(content().string(containsString("120")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "abc", "12.5", ""})
    void amountThatIsNotAPositiveWholeNumberIsRejected(String amount) throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        long food = createCategory(alice, "餐飲");

        addEntry(alice, food, "EXPENSE", amount, "bad")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("金額必須是正整數")));

        assertThat(entryRepository.count()).isZero();
    }

    private long onlyEntryId() {
        return entryRepository.findAll().get(0).getId();
    }

    @Test
    void ownerCanEditAnEntry() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        long food = createCategory(alice, "餐飲");
        addEntry(alice, food, "EXPENSE", "120", "午餐便當");

        mockMvc.perform(post("/entries/" + onlyEntryId()).with(csrf()).session(alice)
                        .param("date", "2026-12-02")
                        .param("type", "EXPENSE")
                        .param("amount", "150")
                        .param("categoryId", String.valueOf(food))
                        .param("note", "晚餐火鍋"))
                .andExpect(redirectedUrl("/entries"));

        mockMvc.perform(get("/entries").session(alice))
                .andExpect(content().string(containsString("晚餐火鍋")))
                .andExpect(content().string(not(containsString("午餐便當"))));
    }

    @Test
    void ownerCanDeleteAnEntry() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        long food = createCategory(alice, "餐飲");
        addEntry(alice, food, "EXPENSE", "120", "午餐便當");

        mockMvc.perform(post("/entries/" + onlyEntryId() + "/delete").with(csrf()).session(alice))
                .andExpect(redirectedUrl("/entries"));

        assertThat(entryRepository.count()).isZero();
    }

    @Test
    void otherUsersCannotSeeEditOrDeleteMyEntry() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        MockHttpSession bob = TestLogin.registerAndLogin(mockMvc, "bob@test.com");
        long food = createCategory(alice, "餐飲");
        addEntry(alice, food, "EXPENSE", "120", "Alice的私密帳目");
        long id = onlyEntryId();

        mockMvc.perform(get("/entries").session(bob))
                .andExpect(content().string(not(containsString("Alice的私密帳目"))));
        mockMvc.perform(get("/entries/" + id + "/edit").session(bob)).andExpect(status().isNotFound());
        mockMvc.perform(post("/entries/" + id).with(csrf()).session(bob)
                        .param("date", "2026-12-02").param("type", "EXPENSE").param("amount", "1")
                        .param("categoryId", String.valueOf(food)).param("note", "hacked"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/entries/" + id + "/delete").with(csrf()).session(bob))
                .andExpect(status().isNotFound());

        assertThat(entryRepository.count()).isEqualTo(1);
    }

    @Test
    void cannotFileAnEntryUnderSomeoneElsesCategory() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        MockHttpSession bob = TestLogin.registerAndLogin(mockMvc, "bob@test.com");
        long alicesCategory = createCategory(alice, "餐飲");

        addEntry(bob, alicesCategory, "EXPENSE", "10", "x").andExpect(status().isNotFound());

        assertThat(entryRepository.count()).isZero();
    }

    @Test
    void ownerSeesTheEditFormFilledWithCurrentValues() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        long food = createCategory(alice, "餐飲");
        addEntry(alice, food, "EXPENSE", "120", "午餐便當");

        mockMvc.perform(get("/entries/" + onlyEntryId() + "/edit").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("午餐便當")))
                .andExpect(content().string(containsString("120")));
    }

    @Test
    void entriesPageOpensForANewUserWithNoCategories() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");

        mockMvc.perform(get("/entries").session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("請先到")));
    }
}
