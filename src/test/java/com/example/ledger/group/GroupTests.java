package com.example.ledger.group;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.ledger.support.AbstractWebTest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

class GroupTests extends AbstractWebTest {

    private long createGroup(MockHttpSession session, String name) throws Exception {
        mockMvc.perform(post("/groups").with(csrf()).session(session).param("name", name))
                .andExpect(redirectedUrlPattern("/groups/*"));
        return jdbc.queryForObject("select id from expense_group where name = ?", Long.class, name);
    }

    private String inviteCodeOf(long groupId) {
        return jdbc.queryForObject("select invite_code from expense_group where id = ?", String.class, groupId);
    }

    @Test
    void creatorBecomesAMemberAndSeesTheInviteCode() throws Exception {
        MockHttpSession alice = login("alice@test.com");

        long id = createGroup(alice, "旅行團");

        mockMvc.perform(get("/groups/" + id).session(alice))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("旅行團")))
                .andExpect(content().string(containsString("alice@test.com")))
                .andExpect(content().string(containsString(inviteCodeOf(id))));
    }

    @Test
    void anotherUserCanJoinWithTheInviteCode() throws Exception {
        MockHttpSession alice = login("alice@test.com");
        MockHttpSession bob = login("bob@test.com");
        long id = createGroup(alice, "旅行團");

        mockMvc.perform(post("/groups/join").with(csrf()).session(bob).param("code", inviteCodeOf(id)))
                .andExpect(redirectedUrl("/groups/" + id));

        mockMvc.perform(get("/groups/" + id).session(bob))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("bob@test.com")));
    }

    @Test
    void anInvalidInviteCodeShowsAnError() throws Exception {
        MockHttpSession bob = login("bob@test.com");

        mockMvc.perform(post("/groups/join").with(csrf()).session(bob).param("code", "NOSUCHCODE"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("邀請碼無效")));
    }

    @Test
    void joiningTwiceDoesNotDuplicateTheMember() throws Exception {
        MockHttpSession alice = login("alice@test.com");
        MockHttpSession bob = login("bob@test.com");
        long id = createGroup(alice, "旅行團");

        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/groups/join").with(csrf()).session(bob).param("code", inviteCodeOf(id)));
        }

        Integer members = jdbc.queryForObject("select count(*) from group_member where group_id = ?",
                Integer.class, id);
        assertThat(members).isEqualTo(2);
    }

    @Test
    void aNonMemberCannotOpenTheGroupPage() throws Exception {
        MockHttpSession alice = login("alice@test.com");
        MockHttpSession bob = login("bob@test.com");
        long id = createGroup(alice, "旅行團");

        mockMvc.perform(get("/groups/" + id).session(bob)).andExpect(status().isNotFound());
    }

    @Test
    void theGroupListOnlyShowsMyGroups() throws Exception {
        MockHttpSession alice = login("alice@test.com");
        MockHttpSession bob = login("bob@test.com");
        createGroup(alice, "Alice的旅行團");
        createGroup(bob, "Bob的室友");

        mockMvc.perform(get("/groups").session(alice))
                .andExpect(content().string(containsString("Alice的旅行團")))
                .andExpect(content().string(not(containsString("Bob的室友"))));
    }
}
