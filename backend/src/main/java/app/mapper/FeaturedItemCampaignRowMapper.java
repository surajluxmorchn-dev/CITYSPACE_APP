package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.FeaturedItemCampaign;

@Component
public class FeaturedItemCampaignRowMapper
        implements RowMapper<FeaturedItemCampaign> {

    @Override
    public FeaturedItemCampaign mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        FeaturedItemCampaign campaign = new FeaturedItemCampaign();

        campaign.setId(rs.getLong("id"));
        campaign.setFeaturedItemId(rs.getLong("featured_item_id"));
        campaign.setCampaignName(rs.getString("campaign_name"));

        if (rs.getDate("start_date") != null) {
            campaign.setStartDate(
                    rs.getDate("start_date").toLocalDate());
        }

        if (rs.getDate("end_date") != null) {
            campaign.setEndDate(
                    rs.getDate("end_date").toLocalDate());
        }

        campaign.setBudget(rs.getBigDecimal("budget"));
        campaign.setBudgetUsed(rs.getBigDecimal("budget_used"));
        campaign.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            campaign.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime());
        }

        if (rs.getTimestamp("updated_at") != null) {
            campaign.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime());
        }

        return campaign;
    }
}