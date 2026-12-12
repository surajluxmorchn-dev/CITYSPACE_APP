
package app.dao.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.EventsRegistrationDao;
import app.entity.EventsRegistrationEntity;
import app.mapper.ApplicationMapper;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class EventsRegistrationDaoImpl implements EventsRegistrationDao {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Value("${events.findByVendorId}")
	private String findByVendorIdQuery;

	@Value("${events.findAll}")
	private String findAllQuery;

	@Value("${events.search}")
	private String searchQuery;

	@Value("${events.count}")
	private String countQuery;

	@Override
	public Optional<EventsRegistrationEntity> findByVendorId(String vendorId) {

		return jdbcTemplate.query(findByVendorIdQuery, ApplicationMapper.EVENTS, vendorId).stream().findFirst();
	}

	@Override
	public List<EventsRegistrationEntity> findAll() {

		return jdbcTemplate.query(findAllQuery, ApplicationMapper.EVENTS);
	}

	@Override
	public List<EventsRegistrationEntity> search(String search) {

		if (search == null || search.isBlank()) {
			return findAll();
		}

		String keyword = "%" + search.trim() + "%";

		return jdbcTemplate.query(searchQuery, ApplicationMapper.EVENTS, keyword, keyword, keyword);
	}

	@Override
	public Long countAll() {

		Long count = jdbcTemplate.queryForObject(countQuery, Long.class);

		return count == null ? 0L : count;
	}
}
