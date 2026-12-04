package com.example.ledger.support;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base class for tests that drive the app over HTTP. It is deliberately not transactional: every request
 * then ends its own database session like in the running app, so lazy-loading mistakes show up here.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractWebTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @BeforeEach
    @AfterEach
    void resetDatabase() {
        TestDatabase.reset(jdbc);
    }

    protected MockHttpSession login(String email) throws Exception {
        return TestLogin.registerAndLogin(mockMvc, email);
    }
}
