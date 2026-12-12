package app.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.PaymentAcceptedCurrencyDao;
import app.entity.PaymentAcceptedCurrency;
import app.mapper.PaymentAcceptedCurrencyRowMapper;

@Repository
public class PaymentAcceptedCurrencyDaoImpl implements PaymentAcceptedCurrencyDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PaymentAcceptedCurrencyRowMapper paymentAcceptedCurrencyRowMapper;

    @Value("${paymentAcceptedCurrency.getAll}")
    private String getAllAcceptedCurrenciesQuery;

    @Value("${paymentAcceptedCurrency.getById}")
    private String getAcceptedCurrencyByIdQuery;

    @Value("${paymentAcceptedCurrency.getByCode}")
    private String getAcceptedCurrencyByCodeQuery;

    @Value("${paymentAcceptedCurrency.insert}")
    private String insertAcceptedCurrencyQuery;

    @Value("${paymentAcceptedCurrency.update}")
    private String updateAcceptedCurrencyQuery;

    @Value("${paymentAcceptedCurrency.delete}")
    private String deleteAcceptedCurrencyQuery;

    @Value("${paymentAcceptedCurrency.updateStatus}")
    private String updateAcceptedCurrencyStatusQuery;

    @Override
    public List<PaymentAcceptedCurrency> getAllAcceptedCurrencies() {

        return jdbcTemplate.query(
                getAllAcceptedCurrenciesQuery,
                paymentAcceptedCurrencyRowMapper
        );
    }

    @Override
    public PaymentAcceptedCurrency getAcceptedCurrencyById(Long currencyId) {

        try {
            return jdbcTemplate.queryForObject(
                    getAcceptedCurrencyByIdQuery,
                    paymentAcceptedCurrencyRowMapper,
                    currencyId
            );

        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public PaymentAcceptedCurrency getAcceptedCurrencyByCode(String currencyCode) {

        try {
            return jdbcTemplate.queryForObject(
                    getAcceptedCurrencyByCodeQuery,
                    paymentAcceptedCurrencyRowMapper,
                    currencyCode
            );

        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public int insertAcceptedCurrency(PaymentAcceptedCurrency currency) {

    	KeyHolder keyHolder = new GeneratedKeyHolder();

    	int rowsAffected = jdbcTemplate.update(
    	        new PreparedStatementCreator() {

    	            @Override
    	            public PreparedStatement createPreparedStatement(Connection connection)
    	                    throws java.sql.SQLException {

    	                PreparedStatement ps = connection.prepareStatement(
    	                        insertAcceptedCurrencyQuery,
    	                        Statement.RETURN_GENERATED_KEYS
    	                );

    	                ps.setString(1, currency.getCurrencyCode());
    	                ps.setString(2, currency.getCurrencyName());
    	                ps.setString(3, currency.getCurrencySymbol());
    	                ps.setBigDecimal(4, currency.getExchangeRate());
    	                ps.setBoolean(5, currency.getStatus());

    	                return ps;
    	            }
    	        },
    	        keyHolder
    	);
        if (keyHolder.getKey() != null) {
            currency.setCurrencyId(keyHolder.getKey().longValue());
        }

        return 1;
    }

    @Override
    public int updateAcceptedCurrency(PaymentAcceptedCurrency currency) {

        return jdbcTemplate.update(
                updateAcceptedCurrencyQuery,
                currency.getCurrencyCode(),
                currency.getCurrencyName(),
                currency.getCurrencySymbol(),
                currency.getExchangeRate(),
                currency.getStatus(),
                currency.getCurrencyId()
        );
    }

    @Override
    public int deleteAcceptedCurrency(Long currencyId) {

        return jdbcTemplate.update(
                deleteAcceptedCurrencyQuery,
                currencyId
        );
    }

    @Override
    public int updateAcceptedCurrencyStatus(Long currencyId, Boolean status) {

        return jdbcTemplate.update(
                updateAcceptedCurrencyStatusQuery,
                status,
                currencyId
        );
    }
}