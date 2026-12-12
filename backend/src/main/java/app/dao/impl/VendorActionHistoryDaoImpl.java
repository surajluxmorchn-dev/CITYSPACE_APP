
package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorActionHistoryDao;
import app.entity.VendorActionHistory;
import app.mapper.ApplicationMapper;
import app.util.VendorActionType;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class VendorActionHistoryDaoImpl implements VendorActionHistoryDao {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Value("${vendor.history.insert}")
	private String insertQuery;

	@Value("${vendor.history.findById}")
	private String findByIdQuery;

	@Value("${vendor.history.findByVendorId}")
	private String findByVendorIdQuery;

	@Value("${vendor.history.findAll}")
	private String findAllQuery;

	@Value("${vendor.history.findByActionType}")
	private String findByActionTypeQuery;

	@Value("${vendor.history.findByDateRange}")
	private String findByDateRangeQuery;

	@Value("${vendor.history.monthlyCount}")
	private String monthlyCountQuery;

@Override
@Transactional
public VendorActionHistory save(VendorActionHistory history) {

    GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

    int updated = jdbcTemplate.update(connection -> {

        PreparedStatement ps = connection.prepareStatement(
                insertQuery,
                Statement.RETURN_GENERATED_KEYS);

        // 1. Vendor ID
        ps.setString(1, history.getVendorId());

        // 2. Category
        ps.setString(2, history.getCategory().name());

        // 3. Admin ID
        ps.setLong(3, history.getAdminId());

        // 4. Action Type
        ps.setString(4, history.getActionType().name());

        // 5. Reason
        ps.setString(5,
                history.getReason() != null
                        ? history.getReason().name()
                        : null);

        // 6. Internal Notes
        ps.setString(6, history.getInternalNotes());

        // 7. Action Date
        ps.setTimestamp(7,
                Timestamp.valueOf(history.getActionDate()));

        // 8. Block Start Date
        ps.setTimestamp(8,
                history.getBlockStartDate() != null
                        ? Timestamp.valueOf(
                                history.getBlockStartDate())
                        : null);

        // 9. Block End Date
        ps.setTimestamp(9,
                history.getBlockEndDate() != null
                        ? Timestamp.valueOf(
                                history.getBlockEndDate())
                        : null);

        // 10. Created Date
        ps.setTimestamp(10,
                Timestamp.valueOf(history.getCreatedAt()));

        // 11. Payout Amount - IMPORTANT
        ps.setBigDecimal(11, history.getPayoutAmount());

        return ps;

    }, keyHolder);

    if (updated != 1) {
        throw new IllegalStateException(
                "Failed to save vendor action history");
    }

    Number generatedKey = keyHolder.getKey();

    if (generatedKey == null) {
        throw new IllegalStateException(
                "Failed to generate history ID");
    }

    history.setHistoryId(generatedKey.longValue());

    return history;
}

	@Override
	public Optional<VendorActionHistory> findById(Long historyId) {

		return jdbcTemplate.query(findByIdQuery, ApplicationMapper.HISTORY, historyId).stream().findFirst();
	}

	@Override
	public List<VendorActionHistory> findByVendorId(String vendorId) {

		return jdbcTemplate.query(findByVendorIdQuery, ApplicationMapper.HISTORY, vendorId);
	}

	@Override
	public List<VendorActionHistory> findAll() {

		return jdbcTemplate.query(findAllQuery, ApplicationMapper.HISTORY);
	}

	@Override
	public List<VendorActionHistory> findByActionType(VendorActionType actionType) {

		return jdbcTemplate.query(findByActionTypeQuery, ApplicationMapper.HISTORY, actionType.name());
	}

	@Override
	public List<VendorActionHistory> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {

		return jdbcTemplate.query(findByDateRangeQuery, ApplicationMapper.HISTORY, Timestamp.valueOf(startDate),
				Timestamp.valueOf(endDate));
	}

	@Override
	public Long countMonthlyActions(LocalDateTime startDate, LocalDateTime endDate) {

		Long count = jdbcTemplate.queryForObject(monthlyCountQuery, Long.class, Timestamp.valueOf(startDate),
				Timestamp.valueOf(endDate));

		return count == null ? 0L : count;
	}
}
