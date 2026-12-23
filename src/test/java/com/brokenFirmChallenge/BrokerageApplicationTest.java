package com.brokenFirmChallenge;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "BROKERAGE_ADMIN_PASSWORD=test-admin-only",
        "BROKERAGE_CUSTOMER_PASSWORD=test-customer-only"
})
class BrokerageApplicationTest {
    @Autowired
    private JdbcTemplate database;

    @Test
    void initializesDemoSchemaAndOrdersInEmbeddedDatabase() {
        assertThat(database.queryForObject("SELECT COUNT(*) FROM orders", Long.class)).isPositive();
    }
}
