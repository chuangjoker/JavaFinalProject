package com.example.ledger.personal;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ledger.support.TestLogin;
import com.example.ledger.user.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Deliberately NOT @Transactional: in the running app every request ends its database session before
 * the template renders, so lazy associations must already be loaded. A class-level @Transactional would
 * hide that.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EntryListingWithoutTransactionTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PersonalEntryRepository entryRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private UserRepository userRepository;

    @AfterEach
    void cleanUp() {
        entryRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void entriesPageRendersCategoryNameOfExistingEntries() throws Exception {
        MockHttpSession session = TestLogin.registerAndLogin(mockMvc, "lazy-" + UUID.randomUUID() + "@test.com");
        mockMvc.perform(post("/categories").with(csrf()).session(session).param("name", "餐飲"));
        long categoryId = categoryRepository.findAll().get(0).getId();
        mockMvc.perform(post("/entries").with(csrf()).session(session)
                .param("date", "2026-12-01").param("type", "EXPENSE").param("amount", "120")
                .param("categoryId", String.valueOf(categoryId)).param("note", "午餐便當"));

        mockMvc.perform(get("/entries").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("午餐便當")));
    }

    @Test
    void editUpdateAndDeleteFlowsWorkWhenEachRequestEndsItsOwnSession() throws Exception {
        MockHttpSession session = TestLogin.registerAndLogin(mockMvc, "flow-" + UUID.randomUUID() + "@test.com");
        mockMvc.perform(post("/categories").with(csrf()).session(session).param("name", "餐飲"));
        long categoryId = categoryRepository.findAll().get(0).getId();
        mockMvc.perform(post("/entries").with(csrf()).session(session)
                .param("date", "2026-12-01").param("type", "EXPENSE").param("amount", "120")
                .param("categoryId", String.valueOf(categoryId)).param("note", "午餐便當"));
        long entryId = entryRepository.findAll().get(0).getId();

        mockMvc.perform(get("/entries/" + entryId + "/edit").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("午餐便當")));

        mockMvc.perform(post("/entries/" + entryId).with(csrf()).session(session)
                        .param("date", "2026-12-02").param("type", "INCOME").param("amount", "999")
                        .param("categoryId", String.valueOf(categoryId)).param("note", "改過了"))
                .andExpect(redirectedUrl("/entries"));
        mockMvc.perform(get("/entries").session(session))
                .andExpect(content().string(containsString("改過了")));

        mockMvc.perform(post("/categories/" + categoryId + "/delete").with(csrf()).session(session))
                .andExpect(content().string(containsString("還有 1 筆帳目在使用")));

        mockMvc.perform(post("/entries/" + entryId + "/delete").with(csrf()).session(session))
                .andExpect(redirectedUrl("/entries"));
        mockMvc.perform(post("/categories/" + categoryId + "/delete").with(csrf()).session(session))
                .andExpect(redirectedUrl("/categories"));
    }
}
