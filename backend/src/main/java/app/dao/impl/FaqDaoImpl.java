package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.core.env.Environment;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.FaqDao;
import app.entity.Faq;
import app.mapper.FaqRowMapper;

@Repository
public class FaqDaoImpl implements FaqDao {

    private final JdbcTemplate jdbcTemplate;
    private final Environment environment;
    private final FaqRowMapper faqRowMapper;

    public FaqDaoImpl(
            JdbcTemplate jdbcTemplate,
            Environment environment,
            FaqRowMapper faqRowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.environment = environment;
        this.faqRowMapper = faqRowMapper;
    }

    @Override
    public List<Faq> getAllFaqs(String category, String status) {

        String sql = environment.getRequiredProperty("faq.get.all");

        return jdbcTemplate.query(
                sql,
                faqRowMapper,
                category, category,
                status, status
        );
    }

    @Override
    public Optional<Faq> getFaqById(Long id) {

        String sql = environment.getRequiredProperty("faq.get.by.id");

        try {
            return Optional.ofNullable(
                    jdbcTemplate.queryForObject(sql, faqRowMapper, id));
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    @Override
    public Faq saveFaq(Faq faq) {

        String sql = environment.getRequiredProperty("faq.insert");

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, faq.getQuestion());
            ps.setString(2, faq.getAnswer());
            ps.setString(3, faq.getCategory());
            ps.setString(4, faq.getStatus());
            ps.setInt(5, faq.getDisplayOrder());

            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            faq.setId(keyHolder.getKey().longValue());
        }

        return getFaqById(faq.getId()).orElse(faq);
    }

    @Override
    public Faq updateFaq(Faq faq) {

        String sql = environment.getRequiredProperty("faq.update");

        jdbcTemplate.update(
                sql,
                faq.getQuestion(),
                faq.getAnswer(),
                faq.getCategory(),
                faq.getStatus(),
                faq.getDisplayOrder(),
                faq.getId()
        );

        return getFaqById(faq.getId()).orElse(faq);
    }

    @Override
    public void deleteFaq(Long id) {

        String sql = environment.getRequiredProperty("faq.delete");

        jdbcTemplate.update(sql, id);
    }
}