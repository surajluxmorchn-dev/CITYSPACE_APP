package app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class VendorBankDatabaseInitializer {

    private final JdbcTemplate jdbcTemplate;

    @Value("${vendorBank.createTable}")
    private String createTableSql;

    public VendorBankDatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initialize() {
        jdbcTemplate.execute(createTableSql);
        System.out.println("Vendor Bank table initialized successfully.");
    }
}