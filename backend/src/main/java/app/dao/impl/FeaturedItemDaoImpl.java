package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Repository;

import app.dao.FeaturedItemDao;
import app.entity.FeaturedItem;
import app.mapper.FeaturedItemRowMapper;

@Repository
public class FeaturedItemDaoImpl implements FeaturedItemDao {

    private final JdbcTemplate jdbcTemplate;
    private final Environment environment;
    private final FeaturedItemRowMapper featuredItemRowMapper;

    public FeaturedItemDaoImpl(
            JdbcTemplate jdbcTemplate,
            Environment environment,
            FeaturedItemRowMapper featuredItemRowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.environment = environment;
        this.featuredItemRowMapper = featuredItemRowMapper;
    }

    @Override
    public List<FeaturedItem> getAllFeaturedItems(
            String category, String regionId, String search) {

        String sql = environment.getRequiredProperty(
                "featured.item.get.all");

        return jdbcTemplate.query(
                sql,
                featuredItemRowMapper,
                category, category,
                regionId, regionId,
                search, search
        );
    }

    @Override
    public Optional<FeaturedItem> getFeaturedItemById(Long id) {

        String sql = environment.getRequiredProperty(
                "featured.item.get.by.id");

        try {
            FeaturedItem item = jdbcTemplate.queryForObject(
                    sql,
                    featuredItemRowMapper,
                    id
            );

            return Optional.ofNullable(item);

        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    @Override
    public FeaturedItem saveFeaturedItem(FeaturedItem item) {

        String sql = environment.getRequiredProperty(
                "featured.item.insert");

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, item.getListingId());
            ps.setString(2, item.getCategory());
            ps.setString(3, item.getRegionId());
            ps.setInt(4, item.getPriorityOrder());
            ps.setBoolean(5, item.getIsPinned());
            ps.setBoolean(6, item.getIsSponsored());
            ps.setString(7, item.getStatus());

            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            item.setId(keyHolder.getKey().longValue());
        }

        return getFeaturedItemById(item.getId()).orElse(item);
    }

    @Override
    public FeaturedItem updateFeaturedItem(FeaturedItem item) {

        String sql = environment.getRequiredProperty(
                "featured.item.update");

        jdbcTemplate.update(
                sql,
                item.getPriorityOrder(),
                item.getIsPinned(),
                item.getIsSponsored(),
                item.getStatus(),
                item.getId()
        );

        return getFeaturedItemById(item.getId()).orElse(item);
    }

    @Override
    public void deleteFeaturedItem(Long id) {

        String sql = environment.getRequiredProperty(
                "featured.item.delete");

        jdbcTemplate.update(sql, id);
    }

    @Override
    public long countFeaturedItems(String category, String regionId) {

        String sql = environment.getRequiredProperty(
                "featured.item.count");

        Long count = jdbcTemplate.queryForObject(
                sql, Long.class, category, regionId);

        return count != null ? count : 0;
    }

    @Override
    public boolean existsByListingIdAndCategoryAndRegionId(
            String listingId, String category, String regionId) {

        String sql = environment.getRequiredProperty(
                "featured.item.exists");

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                listingId,
                category,
                regionId
        );

        return count != null && count > 0;
    }

    // Featured Items Preview
    @Override
    public List<FeaturedItem> getFeaturedItemsPreview(
            String category,
            String regionId,
            int displayCount) {

        String sql = environment.getRequiredProperty(
                "featured.item.preview");

        return jdbcTemplate.query(
                sql,
                featuredItemRowMapper,
                category,
                regionId,
                displayCount
        );
    }
}