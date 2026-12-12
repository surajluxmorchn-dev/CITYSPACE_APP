
package app.dao.impl;

import java.util.ResourceBundle;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.PromoCodeDao;
import app.entity.PromoCode;
import app.exception.ResourceNotFoundException;
import app.mapper.PromoCodeRowMapper;

@Repository
public class PromoCodeDaoImpl implements PromoCodeDao {

    private final JdbcTemplate jdbcTemplate;
    private final ResourceBundle sqlProperties;

    public PromoCodeDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.sqlProperties = ResourceBundle.getBundle("SQL");
    }

    @Override
    public PromoCode getPromoCodeByCode(String promoCode) {

        String sql = sqlProperties.getString("GET_PROMO_CODE_BY_CODE");

        try {
            return jdbcTemplate.queryForObject(
                    sql,
                    new PromoCodeRowMapper(),
                    promoCode
            );

        } catch (EmptyResultDataAccessException ex) {
            throw new ResourceNotFoundException("Promo code not found");
        }
    }
}
