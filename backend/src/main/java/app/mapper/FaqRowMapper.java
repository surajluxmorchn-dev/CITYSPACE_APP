package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.Faq;

@Component
public class FaqRowMapper implements RowMapper<Faq> {

    @Override
    public Faq mapRow(ResultSet rs, int rowNum) throws SQLException {

        Faq faq = new Faq();

        faq.setId(rs.getLong("id"));
        faq.setQuestion(rs.getString("question"));
        faq.setAnswer(rs.getString("answer"));
        faq.setCategory(rs.getString("category"));
        faq.setStatus(rs.getString("status"));
        faq.setDisplayOrder(rs.getInt("display_order"));

        if (rs.getTimestamp("created_at") != null) {
            faq.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime());
        }

        if (rs.getTimestamp("updated_at") != null) {
            faq.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime());
        }

        return faq;
    }
}