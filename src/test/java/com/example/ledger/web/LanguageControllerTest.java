package com.example.ledger.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LanguageControllerTest {

    @Test
    void goesBackToThePathAndQueryOfTheReferer() {
        assertThat(LanguageController.pageToReturnTo("http://localhost:8080/groups/3?x=1")).isEqualTo("/groups/3?x=1");
    }

    @Test
    void usesTheHomePageWhenThereIsNoUsableReferer() {
        assertThat(LanguageController.pageToReturnTo(null)).isEqualTo("/");
        assertThat(LanguageController.pageToReturnTo("")).isEqualTo("/");
        assertThat(LanguageController.pageToReturnTo("not a url")).isEqualTo("/");
        assertThat(LanguageController.pageToReturnTo("http://localhost/language?lang=en")).isEqualTo("/");
    }

    @Test
    void neverSendsTheReaderToAnotherSite() {
        // Only the path is kept, so a foreign host in the Referer is dropped.
        assertThat(LanguageController.pageToReturnTo("https://evil.example/phish")).isEqualTo("/phish");
        assertThat(LanguageController.pageToReturnTo("https://evil.example")).isEqualTo("/");
        assertThat(LanguageController.pageToReturnTo("//evil.example/x")).isEqualTo("/x");
        // A path that starts with two slashes would be read as another site, so it is refused.
        assertThat(LanguageController.pageToReturnTo("http://localhost//evil.example")).isEqualTo("/");
    }
}
