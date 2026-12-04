package com.example.ledger.support;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;

/** Empties every table of the in-memory test database. */
public final class TestDatabase {

    private TestDatabase() {
    }

    public static void reset(JdbcTemplate jdbc) {
        List<String> tables = jdbc.queryForList(
                "select table_name from information_schema.tables "
                        + "where table_schema = 'PUBLIC' and table_type = 'BASE TABLE'", String.class);
        jdbc.execute("SET REFERENTIAL_INTEGRITY FALSE");
        for (String table : tables) {
            jdbc.execute("TRUNCATE TABLE \"" + table + "\" RESTART IDENTITY");
        }
        jdbc.execute("SET REFERENTIAL_INTEGRITY TRUE");
    }
}
