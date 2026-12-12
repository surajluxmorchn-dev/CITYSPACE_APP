
package app.dao;

import java.util.Optional;

import app.entity.AdminPasswordResetToken;

public interface AdminPasswordResetTokendao {

    boolean saveToken(AdminPasswordResetToken token);

    Optional<AdminPasswordResetToken> findLatestToken(Long adminId);

    boolean markTokenAsUsed(Long tokenId);

    boolean invalidatePreviousTokens(Long adminId);
}
