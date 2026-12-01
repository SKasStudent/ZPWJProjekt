package org.example.integration;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

public class IntegrationTest {
    static final PostgreSQLContainer PSQL = new PostgreSQLContainer("postgres:16");

    static { PSQL.start();}

    @DynamicPropertySource
    static void db(DynamicPropertyRegistry r){
        r.add("spring.datasource.url", PSQL::getJdbcUrl);
        r.add("spring.datasource.username", PSQL::getUsername);
        r.add("spring.datasource.password", PSQL::getPassword);
    }
}
