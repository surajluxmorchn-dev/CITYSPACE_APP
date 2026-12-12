package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.FeaturedItemSettingsDao;
import app.entity.FeaturedItemSettings;
import app.mapper.FeaturedItemSettingsRowMapper;

@Repository
public class FeaturedItemSettingsDaoImpl
        implements FeaturedItemSettingsDao {

    private final JdbcTemplate jdbcTemplate;
    private final Environment environment;
    private final FeaturedItemSettingsRowMapper rowMapper;

    public FeaturedItemSettingsDaoImpl(
            JdbcTemplate jdbcTemplate,
            Environment environment,
            FeaturedItemSettingsRowMapper rowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.environment = environment;
        this.rowMapper = rowMapper;
    }

    @Override
    public FeaturedItemSettings getSettings(
            String category,
            String regionId) {

        String sql = environment.getProperty("featured.settings.get");

        List<FeaturedItemSettings> results =
                jdbcTemplate.query(sql, rowMapper, category, regionId);

        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public FeaturedItemSettings saveSettings(
            FeaturedItemSettings settings) {

        String sql = environment.getProperty("featured.settings.insert");

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, settings.getCategory());
            ps.setString(2, settings.getRegionId());
            ps.setInt(3, settings.getDisplayCount());
            ps.setBoolean(4, settings.getFillEmptySlots());

            return ps;

        }, keyHolder);

        if (keyHolder.getKey() != null) {
            settings.setId(keyHolder.getKey().longValue());
        }

        return settings;
    }

    @Override
    public FeaturedItemSettings updateSettings(
            FeaturedItemSettings settings) {

        String sql = environment.getProperty("featured.settings.update");

        jdbcTemplate.update(
                sql,
                settings.getDisplayCount(),
                settings.getFillEmptySlots(),
                settings.getId()
        );

        return settings;
    }
}