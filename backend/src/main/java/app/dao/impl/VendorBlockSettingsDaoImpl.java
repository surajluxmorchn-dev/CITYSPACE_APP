
package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorBlockSettingsDao;
import app.entity.VendorBlockSettings;
import app.mapper.ApplicationMapper;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class VendorBlockSettingsDaoImpl implements VendorBlockSettingsDao {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Value("${vendor.block.settings.insert}")
	private String insertQuery;

	@Value("${vendor.block.settings.findById}")
	private String findByIdQuery;

	@Value("${vendor.block.settings.findByHistoryId}")
	private String findByHistoryIdQuery;

	@Override
	@Transactional
	public VendorBlockSettings save(VendorBlockSettings settings) {

		if (settings.getSettingId() != null) {
			throw new IllegalArgumentException("Block settings already have an ID");
		}

		if (settings.getHistoryId() == null || settings.getHistoryId().getHistoryId() == null) {
			throw new IllegalArgumentException("Saved action history ID is required");
		}

		if (settings.getCreatedAt() == null) {
			settings.setCreatedAt(LocalDateTime.now());
		}

		GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

		int updated = jdbcTemplate.update(connection -> {

			PreparedStatement ps = connection.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);

			ps.setLong(1, settings.getHistoryId().getHistoryId());

			ps.setBoolean(2, settings.isHideListings());
			ps.setBoolean(3, settings.isStopNewBooking());
			ps.setBoolean(4, settings.isHoldPendingPayouts());
			ps.setBoolean(5, settings.isSendEmails());
			ps.setTimestamp(6, Timestamp.valueOf(settings.getCreatedAt()));

			return ps;

		}, keyHolder);

		if (updated != 1 || keyHolder.getKey() == null) {
			throw new IllegalStateException("Failed to save vendor block settings");
		}

		settings.setSettingId(keyHolder.getKey().longValue());

		return settings;
	}

	@Override
	public Optional<VendorBlockSettings> findById(Long settingId) {

		return jdbcTemplate.query(findByIdQuery, ApplicationMapper.SETTINGS, settingId).stream().findFirst();
	}

	@Override
	public Optional<VendorBlockSettings> findByHistoryId(Long historyId) {

		return jdbcTemplate.query(findByHistoryIdQuery, ApplicationMapper.SETTINGS, historyId).stream().findFirst();
	}
}
