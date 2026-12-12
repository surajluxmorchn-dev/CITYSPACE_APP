
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.AdminPasswordResetToken;

@Component
public class AdminPasswordResetTokenRowMapper
        implements RowMapper<AdminPasswordResetToken> {

    @Override
    public AdminPasswordResetToken mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        AdminPasswordResetToken token =
                new AdminPasswordResetToken();

        token.setTokenId(rs.getLong("token_id"));
        token.setAdminId(rs.getLong("admin_id"));
        token.setTokenHash(rs.getString("token_hash"));

        Timestamp expiryTime = rs.getTimestamp("expiry_time");
        if (expiryTime != null) {
            token.setExpiryTime(expiryTime.toLocalDateTime());
        }

        token.setUsed(rs.getBoolean("used"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            token.setCreatedAt(createdAt.toLocalDateTime());
        }

        return token;
    }
}
