package com.example.ledger.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

/** Demo accounts with a published password must never appear unless someone asks for the demo profile. */
@SpringBootTest
class DemoDataIsOptInTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void theLoaderDoesNotExistWithoutTheDemoProfile() {
        assertThat(context.getBeansOfType(DemoDataLoader.class)).isEmpty();
    }
}
