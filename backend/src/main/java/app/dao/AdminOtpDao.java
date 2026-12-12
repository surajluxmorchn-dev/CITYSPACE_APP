
package app.dao;

import java.util.Optional;

import app.entity.AdminOtp;

public interface AdminOtpDao {

    boolean saveOtp(AdminOtp adminOtp);

    Optional<AdminOtp> findLatestOtp(
            Long adminId,
            String purpose
    );

    Optional<AdminOtp> findLatestOtpForCooldown(
            Long adminId,
            String purpose
    );

    boolean invalidatePreviousOtp(
            Long adminId,
            String purpose
    );

    boolean markOtpAsUsed(Long otpId);
}
