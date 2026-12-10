package com.example.ledger;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import org.junit.jupiter.api.Test;

/** Every text must exist in both languages, otherwise one of them silently shows the other's wording. */
class MessageBundlesTest {

    private static Properties load(String name) throws IOException {
        try (InputStream in = MessageBundlesTest.class.getResourceAsStream("/" + name)) {
            Properties properties = new Properties();
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return properties;
        }
    }

    @Test
    void englishAndChineseHaveTheSameKeys() throws IOException {
        assertThat(load("messages_en.properties").keySet()).containsExactlyInAnyOrderElementsOf(
                load("messages.properties").keySet());
    }

    @Test
    void demoDataIsAvailableInBothLanguages() throws IOException {
        assertThat(load("demo-data_en.properties").keySet()).containsExactlyInAnyOrderElementsOf(
                load("demo-data.properties").keySet());
    }

    @Test
    void englishTextHasNoChineseCharactersExceptTheLanguageNames() throws IOException {
        Properties english = load("messages_en.properties");
        english.forEach((key, value) -> assertThat(value.toString()).as(key.toString())
                .doesNotContainPattern("[\\u4e00-\\u9fff]"));
        load("demo-data_en.properties").forEach((key, value) -> assertThat(value.toString()).as(key.toString())
                .doesNotContainPattern("[\\u4e00-\\u9fff]"));
    }
}
