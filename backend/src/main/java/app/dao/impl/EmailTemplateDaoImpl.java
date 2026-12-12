
package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.EmailTemplateDao;
import app.entity.EmailTemplate;
import app.mapper.EmailTemplateMapper;

@Repository
public class EmailTemplateDaoImpl implements EmailTemplateDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EmailTemplateMapper rowMapper;

    @Value("${email.template.getAll}")
    private String getAllQuery;

    @Value("${email.template.getById}")
    private String getByIdQuery;

    @Value("${email.template.insert}")
    private String insertQuery;

    @Value("${email.template.update}")
    private String updateQuery;

    @Value("${email.template.delete}")
    private String deleteQuery;

    @Value("${email.template.search}")
    private String searchQuery;

    @Value("${email.template.count.total}")
    private String totalCountQuery;

    @Value("${email.template.count.active}")
    private String activeCountQuery;

    @Value("${email.template.count.inactive}")
    private String inactiveCountQuery;

    @Override
    public List<EmailTemplate> getAllTemplates() {

        return jdbcTemplate.query(getAllQuery, rowMapper);
    }

    @Override
    public EmailTemplate getTemplateById(Long id) {

        List<EmailTemplate> results =
                jdbcTemplate.query(getByIdQuery, rowMapper, id);

        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public Long createTemplate(EmailTemplate template) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    insertQuery,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, template.getTemplateName());
            ps.setString(2, template.getSubject());
            ps.setString(3, template.getDescription());
            ps.setString(4, template.getEmailBody());
            ps.setString(5, template.getCategory());
            ps.setString(6, template.getStatus());

            return ps;

        }, keyHolder);

        if (keyHolder.getKey() == null) {
            throw new IllegalStateException(
                    "Unable to generate email template ID");
        }

        return keyHolder.getKey().longValue();
    }

    @Override
    public int updateTemplate(Long id, EmailTemplate template) {

        return jdbcTemplate.update(
                updateQuery,
                template.getTemplateName(),
                template.getSubject(),
                template.getDescription(),
                template.getEmailBody(),
                template.getCategory(),
                template.getStatus(),
                id
        );
    }

    @Override
    public int deleteTemplate(Long id) {

        return jdbcTemplate.update(deleteQuery, id);
    }

    @Override
    public List<EmailTemplate> searchTemplates(
            String keyword,
            String category,
            String status) {

        String searchKeyword = keyword == null ? "" : keyword;

        return jdbcTemplate.query(
                searchQuery,
                rowMapper,
                searchKeyword,
                searchKeyword,
                searchKeyword,
                category,
                category,
                status,
                status
        );
    }

    @Override
    public int getTotalTemplates() {

        Integer count = jdbcTemplate.queryForObject(
                totalCountQuery,
                Integer.class
        );

        return count == null ? 0 : count;
    }

    @Override
    public int getActiveTemplates() {

        Integer count = jdbcTemplate.queryForObject(
                activeCountQuery,
                Integer.class
        );

        return count == null ? 0 : count;
    }

    @Override
    public int getInactiveTemplates() {

        Integer count = jdbcTemplate.queryForObject(
                inactiveCountQuery,
                Integer.class
        );

        return count == null ? 0 : count;
    }
}
