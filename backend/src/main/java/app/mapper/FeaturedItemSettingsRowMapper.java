package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.FeaturedItemSettings;

@Component
public class FeaturedItemSettingsRowMapper
        implements RowMapper<FeaturedItemSettings> {

    @Override
    public FeaturedItemSettings mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        FeaturedItemSettings settings = new FeaturedItemSettings();

        settings.setId(rs.getLong("id"));
        settings.setCategory(rs.getString("category"));
        settings.setRegionId(rs.getString("region_id"));
        settings.setDisplayCount(rs.getInt("display_count"));
        settings.setFillEmptySlots(rs.getBoolean("fill_empty_slots"));

        if (rs.getTimestamp("updated_at") != null) {
            settings.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime());
        }

        return settings;
    }
}