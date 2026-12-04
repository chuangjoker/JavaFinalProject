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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CategoryTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void createdCategoryAppearsInTheList() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");

        mockMvc.perform(post("/categories").with(csrf()).session(alice).param("name", "餐飲"))
                .andExpect(redirectedUrl("/categories"));

        mockMvc.perform(get("/categories").session(alice))
                .andExpect(content().string(containsString("餐飲")));
    }

    @Test
    void sameUserCannotCreateTwoCategoriesWithTheSameName() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        mockMvc.perform(post("/categories").with(csrf()).session(alice).param("name", "餐飲"));

        mockMvc.perform(post("/categories").with(csrf()).session(alice).param("name", " 餐飲 "))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("已有這個分類")));
    }

    @Test
    void differentUsersCanUseTheSameCategoryName() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        MockHttpSession bob = TestLogin.registerAndLogin(mockMvc, "bob@test.com");
        mockMvc.perform(post("/categories").with(csrf()).session(alice).param("name", "餐飲"));

        mockMvc.perform(post("/categories").with(csrf()).session(bob).param("name", "餐飲"))
                .andExpect(redirectedUrl("/categories"));
    }

    private long onlyCategoryId() {
        return categoryRepository.findAll().get(0).getId();
    }

    @Test
    void unusedCategoryCanBeDeleted() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        mockMvc.perform(post("/categories").with(csrf()).session(alice).param("name", "交通"));

        mockMvc.perform(post("/categories/" + onlyCategoryId() + "/delete").with(csrf()).session(alice))
                .andExpect(redirectedUrl("/categories"));

        mockMvc.perform(get("/categories").session(alice))
                .andExpect(content().string(not(containsString("交通"))));
    }

    @Test
    void categoryStillUsedByAnEntryCannotBeDeleted() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        mockMvc.perform(post("/categories").with(csrf()).session(alice).param("name", "餐飲"));
        long food = onlyCategoryId();
        mockMvc.perform(post("/entries").with(csrf()).session(alice)
                .param("date", "2026-12-01").param("type", "EXPENSE").param("amount", "100")
                .param("categoryId", String.valueOf(food)).param("note", "x"));

        mockMvc.perform(post("/categories/" + food + "/delete").with(csrf()).session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("還有 1 筆帳目在使用")));

        assertThat(categoryRepository.count()).isEqualTo(1);
    }

    @Test
    void otherUsersCannotDeleteMyCategory() throws Exception {
        MockHttpSession alice = TestLogin.registerAndLogin(mockMvc, "alice@test.com");
        MockHttpSession bob = TestLogin.registerAndLogin(mockMvc, "bob@test.com");
        mockMvc.perform(post("/categories").with(csrf()).session(alice).param("name", "餐飲"));

        mockMvc.perform(post("/categories/" + onlyCategoryId() + "/delete").with(csrf()).session(bob))
                .andExpect(status().isNotFound());

        assertThat(categoryRepository.count()).isEqualTo(1);
    }
}
