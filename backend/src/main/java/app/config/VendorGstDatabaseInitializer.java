package app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class VendorGstDatabaseInitializer {

    private final JdbcTemplate jdbcTemplate;

    @Value("${vendorGst.createTable}")
    private String createTableSql;

    public VendorGstDatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initialize() {
        jdbcTemplate.execute(createTableSql);
        System.out.println("Vendor GST table initialized successfully.");
    }
}