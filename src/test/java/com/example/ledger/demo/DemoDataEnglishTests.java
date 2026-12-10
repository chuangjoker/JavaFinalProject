package com.example.ledger.demo;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** The "demo" profile: the same story with English data, and the interface in English from the start. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:demoen;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
class DemoDataEnglishTests {

    @Autowired
    private MockMvc mockMvc;

    private MockHttpSession alice() throws Exception {
        return (MockHttpSession) mockMvc.perform(formLogin("/login").user("email", "alice@demo.com")
                .password("demo12345")).andReturn().getRequest().getSession(false);
    }

    @Test
    void theDemoDataAndTheInterfaceAreInEnglish() throws Exception {
        MockHttpSession alice = alice();

        mockMvc.perform(get("/groups").session(alice))
                .andExpect(content().string(containsString("My groups")))
                .andExpect(content().string(containsString("Road Trip")))
                .andExpect(content().string(containsString("Our Home")))
                .andExpect(content().string(not(containsString("旅行團"))));
        mockMvc.perform(get("/entries").session(alice))
                .andExpect(content().string(containsString("Monthly salary")))
                .andExpect(content().string(containsString("Food")));
    }

    @Test
    void theEnglishDemoStillComputesTheSameBalances() throws Exception {
        MockHttpSession alice = alice();
        String groupsPage = mockMvc.perform(get("/groups").session(alice)).andReturn().getResponse()
                .getContentAsString();
        String firstGroup = groupsPage.replaceAll("(?s).*href=\"(/groups/\\d+)\".*", "$1");

        mockMvc.perform(get(firstGroup).session(alice))
                .andExpect(content().string(containsString("Bob owes Alice")))
                .andExpect(content().string(containsString("Guesthouse")));
    }
}
