package com.meetflow.serverside.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConstraintInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DatabaseConstraintInitializer.class);
    private static final String NAME = "ex_meetings_host_no_overlap";
    private final JdbcTemplate jdbc;

    public DatabaseConstraintInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            jdbc.execute("CREATE EXTENSION IF NOT EXISTS btree_gist");
            Integer n = jdbc.queryForObject("SELECT count(*) FROM pg_constraint WHERE conname = ?", Integer.class, NAME);

            if (n != null && n == 0) {
                jdbc.execute("ALTER TABLE meetings ADD CONSTRAINT " + NAME
                                  + " EXCLUDE USING gist (host_id WITH =, tstzrange(start_time, end_time, '[)') WITH &&)"
                                  + " WHERE (status <> 'CANCELLED')");
                log.info("Created exclusion constraint {}", NAME);

            }
        } catch (Exception e) {
            log.warn("Could not create the overlap exclusion constraint (the application lock still protects you): {}", e.getMessage());
        }
    }
}
