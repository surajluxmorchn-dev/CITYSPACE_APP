package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.PromoCode;

import app.util.ApplicabilityType;
import app.util.CampaignStatus;
import app.util.DiscountType;
import app.util.PromoCampaignType;

@Component
public class PromoCodeRowMapper implements RowMapper<PromoCode> {

    @Override
    public PromoCode mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        PromoCode promo = new PromoCode();

        // PRIMARY KEY

        promo.setPromoCodeId(
                rs.getObject("promo_code_id", Long.class));

        // PROMO CODE DETAILS

        promo.setPromoCode(
                rs.getString("promo_code"));

        promo.setCampaignName(
                rs.getString("campaign_name"));

        promo.setCampaignType(
                getEnum(
                        rs,
                        "campaign_type",
                        PromoCampaignType.class
                ));

        promo.setDescription(
                rs.getString("description"));

        // DISCOUNT DETAILS

        promo.setDiscountType(
                getEnum(
                        rs,
                        "discount_type",
                        DiscountType.class
                ));

        promo.setDiscountValue(
                rs.getBigDecimal("discount_value"));

        // VALIDITY DETAILS

        promo.setValidFrom(
                rs.getObject(
                        "valid_from",
                        LocalDateTime.class
                ));

        promo.setValidUntil(
                rs.getObject(
                        "valid_until",
                        LocalDateTime.class
                ));

        // APPLICABILITY

        promo.setApplicability(
                getEnum(
                        rs,
                        "applicability",
                        ApplicabilityType.class
                ));

        // CAMPAIGN STATUS

        promo.setCampaignStatus(
                getEnum(
                        rs,
                        "campaign_status",
                        CampaignStatus.class
                ));

        promo.setEnabled(
                rs.getObject("enabled", Boolean.class));

        // ARCHIVE DETAILS

        promo.setArchivedAt(
                rs.getObject(
                        "archived_at",
                        LocalDateTime.class
                ));

        // AUDIT DETAILS

        promo.setCreatedBy(
                rs.getString("created_by"));

        promo.setUpdatedBy(
                rs.getString("updated_by"));

        promo.setCreatedAt(
                rs.getObject(
                        "created_at",
                        LocalDateTime.class
                ));

        promo.setUpdatedAt(
                rs.getObject(
                        "updated_at",
                        LocalDateTime.class
                ));

        return promo;
    }

    // ==================================================
    // COMMON ENUM CONVERSION
    // ==================================================

    private <T extends Enum<T>> T getEnum(
            ResultSet rs,
            String columnName,
            Class<T> enumType) throws SQLException {

        String value = rs.getString(columnName);

        if (value == null) {
            return null;
        }

        try {

            return Enum.valueOf(
                    enumType,
                    value.trim()
            );

        } catch (IllegalArgumentException ex) {

            throw new SQLException(
                    "Invalid enum value '" + value
                    + "' for column: " + columnName,
                    ex
            );
        }
    }
}