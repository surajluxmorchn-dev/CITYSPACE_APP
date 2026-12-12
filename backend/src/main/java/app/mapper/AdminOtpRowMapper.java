
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.AdminOtp;

@Component
public class AdminOtpRowMapper implements RowMapper<AdminOtp> {

    @Override
    public AdminOtp mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        AdminOtp otp = new AdminOtp();

        otp.setOtpId(rs.getLong("otp_id"));
        otp.setAdminId(rs.getLong("admin_id"));
        otp.setOtpHash(rs.getString("otp_hash"));
        otp.setPurpose(rs.getString("purpose"));

        otp.setExpiryTime(
            rs.getTimestamp("expiry_time").toLocalDateTime()
        );

        otp.setUsed(rs.getBoolean("used"));

        otp.setCreatedAt(
            rs.getTimestamp("created_at").toLocalDateTime()
        );

        return otp;
    }
}
