package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.FeaturedItem;

@Component
public class FeaturedItemRowMapper implements RowMapper<FeaturedItem> {

    @Override
    public FeaturedItem mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        FeaturedItem item = new FeaturedItem();

        item.setId(rs.getLong("id"));
        item.setListingId(rs.getString("listing_id"));
        item.setCategory(rs.getString("category"));
        item.setRegionId(rs.getString("region_id"));
        item.setPriorityOrder(rs.getInt("priority_order"));
        item.setIsPinned(rs.getBoolean("is_pinned"));
        item.setIsSponsored(rs.getBoolean("is_sponsored"));
        item.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            item.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime());
        }

        if (rs.getTimestamp("updated_at") != null) {
            item.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime());
        }

        return item;
    }
}