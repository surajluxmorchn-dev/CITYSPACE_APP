
package app.repository;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VendorProfileSummaryRepository {

    private final JdbcTemplate jdbcTemplate;

    private final String getLatestKycSql;
    private final String getLatestGstSql;
    private final String getLatestBankSql;

    public VendorProfileSummaryRepository(
            JdbcTemplate jdbcTemplate,
            @Value("${vendorKyc.getLatest}") String getLatestKycSql,
            @Value("${vendorGst.getLatest}") String getLatestGstSql,
            @Value("${vendorBank.getLatest}") String getLatestBankSql) {

        this.jdbcTemplate = jdbcTemplate;
        this.getLatestKycSql = getLatestKycSql;
        this.getLatestGstSql = getLatestGstSql;
        this.getLatestBankSql = getLatestBankSql;
    }

    public List<Map<String, Object>> getLatestKyc() {
        return jdbcTemplate.queryForList(getLatestKycSql);
    }

    public List<Map<String, Object>> getLatestGst() {
        return jdbcTemplate.queryForList(getLatestGstSql);
    }

    public List<Map<String, Object>> getLatestBank() {
        return jdbcTemplate.queryForList(getLatestBankSql);
    }
}
