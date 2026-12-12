
package app.dao.impl;

import java.sql.Date;
import java.util.List;
import java.util.Map;

import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import app.dao.TotalVendorsDao;
import app.entity.AdminVendor;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class TotalVendorsDaoImpl implements TotalVendorsDao {

    private final JdbcTemplate jdbcTemplate;
    private final Environment environment;

    private String getSql(String key) {
        return environment.getRequiredProperty(key);
    }

    @Override
    public int getTotalVendors() {
        Integer count = jdbcTemplate.queryForObject(
                getSql("vendor.total.count"),
                Integer.class);
        return count != null ? count : 0;
    }

    @Override
    public int getNewVendors(int days) {
        Integer count = jdbcTemplate.queryForObject(
                getSql("vendor.new.count"),
                Integer.class,
                days);
        return count != null ? count : 0;
    }

    @Override
    public int getActiveVendors() {
        Integer count = jdbcTemplate.queryForObject(
                getSql("vendor.active.count"),
                Integer.class);
        return count != null ? count : 0;
    }

    @Override
    public int getPendingApprovals() {
        Integer count = jdbcTemplate.queryForObject(
                getSql("vendor.pending.count"),
                Integer.class);
        return count != null ? count : 0;
    }

    @Override
    public List<Map<String, Object>> getVendorsByCategory() {
        return jdbcTemplate.queryForList(
                getSql("vendor.category.count"));
    }

    @Override
    public List<Map<String, Object>> getVendorsByCity() {
        return jdbcTemplate.queryForList(
                getSql("vendor.city.count"));
    }

    @Override
    public List<Map<String, Object>> getVendorsByStatus() {
        return jdbcTemplate.queryForList(
                getSql("vendor.status.count"));
    }

    private final RowMapper<AdminVendor> adminVendorRowMapper =
            (rs, rowNum) -> {

        AdminVendor vendor = new AdminVendor();

        vendor.setId(rs.getLong("id"));
        vendor.setVendorCode(rs.getString("vendor_code"));
        vendor.setVendorName(rs.getString("vendor_name"));
        vendor.setContactName(rs.getString("contact_name"));
        vendor.setEmail(rs.getString("email"));
        vendor.setPhone(rs.getString("phone"));
        vendor.setCategory(rs.getString("category"));
        vendor.setCity(rs.getString("city"));
        vendor.setStatus(rs.getString("status"));

        Date joiningDate = rs.getDate("joining_date");

        if (joiningDate != null) {
            vendor.setJoiningDate(joiningDate.toLocalDate());
        }

        vendor.setApproved(rs.getBoolean("approved"));

        return vendor;
    };

    @Override
    public List<AdminVendor> getAllVendors() {

        return jdbcTemplate.query(
                getSql("vendor.all.list"),
                adminVendorRowMapper
        );
    }
}
