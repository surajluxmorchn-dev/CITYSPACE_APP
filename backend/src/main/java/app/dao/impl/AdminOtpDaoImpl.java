
package app.dao.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.AdminOtpDao;
import app.entity.AdminOtp;
import app.mapper.AdminOtpRowMapper;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
@PropertySource("classpath:sql.properties")
public class AdminOtpDaoImpl implements AdminOtpDao {

    private final JdbcTemplate jdbcTemplate;
    private final AdminOtpRowMapper adminOtpRowMapper;

    @Value("${otp.insert}")
    private String insertOtpQuery;

    @Value("${otp.findLatest}")
    private String findLatestOtpQuery;

    @Value("${otp.findLatestAny}")
    private String findLatestAnyOtpQuery;

    @Value("${otp.invalidate}")
    private String invalidateOtpQuery;

    @Value("${otp.markUsed}")
    private String markOtpUsedQuery;

    @Override
    public boolean saveOtp(AdminOtp adminOtp) {

        int result = jdbcTemplate.update(
                insertOtpQuery,
                adminOtp.getAdminId(),
                adminOtp.getOtpHash(),
                adminOtp.getPurpose(),
                adminOtp.getExpiryTime()
        );

        return result > 0;
    }

    @Override
    public Optional<AdminOtp> findLatestOtp(
            Long adminId, String purpose) {

        List<AdminOtp> otpList = jdbcTemplate.query(
                findLatestOtpQuery,
                adminOtpRowMapper,
                adminId,
                purpose
        );

        return otpList.stream().findFirst();
    }

    @Override
    public Optional<AdminOtp> findLatestOtpForCooldown(
            Long adminId, String purpose) {

        List<AdminOtp> otpList = jdbcTemplate.query(
                findLatestAnyOtpQuery,
                adminOtpRowMapper,
                adminId,
                purpose
        );

        return otpList.stream().findFirst();
    }

    @Override
    public boolean invalidatePreviousOtp(
            Long adminId, String purpose) {

        int result = jdbcTemplate.update(
                invalidateOtpQuery,
                adminId,
                purpose
        );

        return result >= 0;
    }

    @Override
    public boolean markOtpAsUsed(Long otpId) {

        int result = jdbcTemplate.update(
                markOtpUsedQuery,
                otpId
        );

        return result > 0;
    }
}
