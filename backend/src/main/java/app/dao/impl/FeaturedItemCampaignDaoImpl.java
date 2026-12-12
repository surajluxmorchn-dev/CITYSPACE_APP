package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.FeaturedItemCampaignDao;
import app.entity.FeaturedItemCampaign;
import app.mapper.FeaturedItemCampaignRowMapper;

@Repository
public class FeaturedItemCampaignDaoImpl
        implements FeaturedItemCampaignDao {

    private final JdbcTemplate jdbcTemplate;
    private final Environment environment;
    private final FeaturedItemCampaignRowMapper rowMapper;

    public FeaturedItemCampaignDaoImpl(
            JdbcTemplate jdbcTemplate,
            Environment environment,
            FeaturedItemCampaignRowMapper rowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.environment = environment;
        this.rowMapper = rowMapper;
    }

    @Override
    public FeaturedItemCampaign saveCampaign(
            FeaturedItemCampaign campaign) {

        String sql = environment.getProperty("featured.campaign.insert");

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setLong(1, campaign.getFeaturedItemId());
            ps.setString(2, campaign.getCampaignName());
            ps.setObject(3, campaign.getStartDate());
            ps.setObject(4, campaign.getEndDate());
            ps.setBigDecimal(5, campaign.getBudget());
            ps.setBigDecimal(6, campaign.getBudgetUsed());
            ps.setString(7, campaign.getStatus());

            return ps;

        }, keyHolder);

        if (keyHolder.getKey() != null) {
            campaign.setId(keyHolder.getKey().longValue());
        }

        return campaign;
    }

    @Override
    public FeaturedItemCampaign getCampaignById(Long id) {

        String sql = environment.getProperty(
                "featured.campaign.get.by.id");

        List<FeaturedItemCampaign> results =
                jdbcTemplate.query(sql, rowMapper, id);

        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public List<FeaturedItemCampaign> getCampaignsByFeaturedItemId(
            Long featuredItemId) {

        String sql = environment.getProperty(
                "featured.campaign.get.by.featured.item");

        return jdbcTemplate.query(sql, rowMapper, featuredItemId);
    }

    @Override
    public FeaturedItemCampaign updateCampaign(
            FeaturedItemCampaign campaign) {

        String sql = environment.getProperty("featured.campaign.update");

        jdbcTemplate.update(
                sql,
                campaign.getCampaignName(),
                campaign.getStartDate(),
                campaign.getEndDate(),
                campaign.getBudget(),
                campaign.getId()
        );

        return campaign;
    }

    @Override
    public void deleteCampaign(Long id) {

        String sql = environment.getProperty("featured.campaign.delete");

        jdbcTemplate.update(sql, id);
    }
}