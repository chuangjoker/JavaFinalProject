package com.example.ledger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ledger.support.AbstractWebTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** The app must look right on a machine without internet access (for example a classroom demo). */
class StaticAssetsTests extends AbstractWebTest {

    private static final String BOOTSTRAP_CSS = "/webjars/bootstrap/5.3.8/css/bootstrap.min.css";

    @Test
    void bootstrapCssIsServedFromTheAppWithoutLoggingIn() throws Exception {
        mockMvc.perform(get(BOOTSTRAP_CSS))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/css"));
    }

    @Test
    void chartJsIsServedFromTheAppWithoutLoggingIn() throws Exception {
        mockMvc.perform(get("/webjars/chart.js/4.5.1/dist/chart.umd.min.js"))
                .andExpect(status().isOk());
    }

    @Test
    void theLoginPageLoadsTheLocalBootstrap() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(BOOTSTRAP_CSS)));
    }

    @Test
    void noTemplateLoadsAnythingFromTheInternet() throws IOException {
        try (Stream<Path> files = Files.walk(Path.of("src/main/resources/templates"))) {
            List<Path> offenders = files.filter(path -> path.toString().endsWith(".html"))
                    .filter(path -> {
                        try {
                            String html = Files.readString(path);
                            return html.contains("href=\"http") || html.contains("src=\"http");
                        } catch (IOException e) {
                            throw new IllegalStateException(e);
                        }
                    })
                    .toList();

            assertThat(offenders).as("templates that load external resources").isEmpty();
        }
    }
}
