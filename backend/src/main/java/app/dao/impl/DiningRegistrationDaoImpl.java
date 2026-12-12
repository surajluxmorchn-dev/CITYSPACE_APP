
package app.dao.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.DiningRegistrationDao;
import app.entity.DiningRegistration;
import app.mapper.ApplicationMapper;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class DiningRegistrationDaoImpl implements DiningRegistrationDao {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Value("${dining.findByVendorId}")
	private String findByVendorIdQuery;

	@Value("${dining.findAll}")
	private String findAllQuery;

	@Value("${dining.search}")
	private String searchQuery;

	@Value("${dining.count}")
	private String countQuery;

	@Override
	public Optional<DiningRegistration> findByVendorId(String vendorId) {

		return jdbcTemplate.query(findByVendorIdQuery, ApplicationMapper.DINING, vendorId).stream().findFirst();
	}

	@Override
	public List<DiningRegistration> findAll() {

		return jdbcTemplate.query(findAllQuery, ApplicationMapper.DINING);
	}

	@Override
	public List<DiningRegistration> search(String search) {

		if (search == null || search.isBlank()) {
			return findAll();
		}

		String keyword = "%" + search.trim() + "%";

		return jdbcTemplate.query(searchQuery, ApplicationMapper.DINING, keyword, keyword, keyword);
	}

	@Override
	public Long countAll() {

		Long count = jdbcTemplate.queryForObject(countQuery, Long.class);

		return count == null ? 0L : count;
	}
}
