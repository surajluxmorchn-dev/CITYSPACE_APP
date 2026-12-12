package app.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.PaymentTaxRateDao;
import app.entity.PaymentTaxRate;
import app.mapper.PaymentTaxRateRowMapper;

@Repository
public class PaymentTaxRateDaoImpl implements PaymentTaxRateDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PaymentTaxRateRowMapper paymentTaxRateRowMapper;

    @Value("${paymentTax.getAllRates}")
    private String getAllRatesQuery;

    @Value("${paymentTax.getRateById}")
    private String getRateByIdQuery;

    @Value("${paymentTax.insertRate}")
    private String insertRateQuery;

    @Value("${paymentTax.updateRate}")
    private String updateRateQuery;

    @Value("${paymentTax.deleteRate}")
    private String deleteRateQuery;

    @Value("${paymentTax.updateRateStatus}")
    private String updateRateStatusQuery;

    // Fetch all tax rates
    @Override
    public List<PaymentTaxRate> getAllTaxRates() {

        return jdbcTemplate.query(
                getAllRatesQuery,
                paymentTaxRateRowMapper
        );
    }

    // Fetch tax rate by ID
    @Override
    public PaymentTaxRate getTaxRateById(Long taxRateId) {

        try {

            return jdbcTemplate.queryForObject(
                    getRateByIdQuery,
                    paymentTaxRateRowMapper,
                    taxRateId
            );

        } catch (org.springframework.dao.EmptyResultDataAccessException e) {

            return null;
        }
    }

    // Insert tax rate and retrieve generated ID
    @Override
    public int insertTaxRate(PaymentTaxRate taxRate) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        int rowsAffected = jdbcTemplate.update(
                new PreparedStatementCreator() {

                    @Override
                    public PreparedStatement createPreparedStatement(
                            Connection connection) throws java.sql.SQLException {

                        PreparedStatement ps = connection.prepareStatement(
                                insertRateQuery,
                                Statement.RETURN_GENERATED_KEYS
                        );

                        ps.setString(1, taxRate.getTaxName());
                        ps.setString(2, taxRate.getRegion());
                        ps.setBigDecimal(3, taxRate.getTaxRate());
                        ps.setString(4, taxRate.getTaxType());
                        ps.setBoolean(5, taxRate.getStatus());

                        return ps;
                    }
                },
                keyHolder
        );

        if (keyHolder.getKey() != null) {
            taxRate.setTaxRateId(keyHolder.getKey().longValue());
        }

        return rowsAffected;
    }

    // Update existing tax rate
    @Override
    public int updateTaxRate(PaymentTaxRate taxRate) {

        return jdbcTemplate.update(
                updateRateQuery,
                taxRate.getTaxName(),
                taxRate.getRegion(),
                taxRate.getTaxRate(),
                taxRate.getTaxType(),
                taxRate.getStatus(),
                taxRate.getTaxRateId()
        );
    }

    // Delete tax rate
    @Override
    public int deleteTaxRate(Long taxRateId) {

        return jdbcTemplate.update(
                deleteRateQuery,
                taxRateId
        );
    }

    // Enable or disable tax rate
    @Override
    public int updateTaxRateStatus(
            Long taxRateId, Boolean status) {

        return jdbcTemplate.update(
                updateRateStatusQuery,
                status,
                taxRateId
        );
    }
}