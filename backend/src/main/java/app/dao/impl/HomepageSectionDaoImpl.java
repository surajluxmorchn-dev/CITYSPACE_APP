package app.dao.impl;

import app.entity.HomepageSection;
import java.util.*;
import app.dao.HomepageSectionDao;
import app.mapper.ApplicationMapper;
import app.exception.GlobalExceptionHandler.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.*;

@Repository
@PropertySource("classpath:sql.properties")
public class HomepageSectionDaoImpl implements HomepageSectionDao {
	private final JdbcTemplate jdbc;

	public HomepageSectionDaoImpl(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	@Value("${homepage.findAll}")
	private String findAllQuery;
	
	@Value("${homepage.findById}")
	private String findByIdQuery;
	
	@Value("${homepage.existsBySectionKeyAndPlatform}")
	private String existsBySectionKeyAndPlatformQuery;
	
	@Value("${homepage.existsBySectionKeyAndPlatformAndIdNot}")
	private String existsBySectionKeyAndPlatformAndIdNotQuery;
	
	@Value("${homepage.insert}")
	private String insertQuery;
	
	@Value("${homepage.update}")
	private String updateQuery;
	
	@Value("${homepage.updateStatus}")
	private String updateStatusQuery;
	
	@Value("${homepage.updateDisplayOrder}")
	private String updateDisplayOrderQuery;
	
	@Value("${homepage.updateConfiguration}")
	private String updateConfigurationQuery;
	
	@Value("${homepage.findByPlatform}")
	private String findByPlatformQuery;
	
	@Value("${homepage.findAllEnabled}")
	private String findAllEnabledQuery;

	@Override
	public List<HomepageSection> findAll() {
		return jdbc.query(findAllQuery, ApplicationMapper.HOMEPAGE_SECTION);
	}

	@Override
	public Optional<HomepageSection> findById(Long id) {
		return jdbc.query(findByIdQuery, ApplicationMapper.HOMEPAGE_SECTION, id).stream().findFirst();
	}

	@Override
	public boolean existsBySectionKeyAndPlatform(String key, String platform) {
		return jdbc.queryForObject(existsBySectionKeyAndPlatformQuery, Long.class, key, platform) > 0;
	}

	@Override
	public boolean existsBySectionKeyAndPlatformAndIdNot(String key, String platform, Long id) {
		return jdbc.queryForObject(existsBySectionKeyAndPlatformAndIdNotQuery, Long.class, key, platform, id) > 0;
	}

	@Override
	public HomepageSection save(HomepageSection section) {
		var holder = new GeneratedKeyHolder();
		jdbc.update(connection -> {
			PreparedStatement ps = connection.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);
			ps.setObject(1, section.getSectionKey());
			ps.setObject(2, section.getTitle());
			ps.setObject(3, section.getDescription());
			ps.setObject(4, section.getSectionType());
			ps.setObject(5, section.getDisplayType());
			ps.setObject(6, section.getPlatform());
			ps.setObject(7, section.getEnabled());
			ps.setObject(8, section.getDisplayOrder());
			ps.setObject(9, section.getItemCount());
			ps.setObject(10, section.getContentSource());
			ps.setObject(11, section.getConfiguration());
			ps.setObject(12, section.getCreatedBy());
			ps.setObject(13, section.getUpdatedBy());
			return ps;
		}, holder);
		if (holder.getKey() == null)
			throw new IllegalStateException("Missing generated ID");
		return findById(holder.getKey().longValue()).orElseThrow();
	}

	@Override
	public HomepageSection update(HomepageSection section) {
		jdbc.update(updateQuery, section.getSectionKey(), section.getTitle(), section.getDescription(),
				section.getSectionType(), section.getDisplayType(), section.getPlatform(), section.getEnabled(),
				section.getDisplayOrder(), section.getItemCount(), section.getContentSource(),
				section.getConfiguration(), section.getUpdatedBy(), section.getId());
		return findById(section.getId()).orElseThrow(() -> new ResourceNotFoundException("Section not found"));
	}

	@Override
	public int updateStatus(Long id, Boolean enabled) {
		return jdbc.update(updateStatusQuery, enabled, id);
	}

	@Override
	public int updateDisplayOrder(Long id, Integer order) {
		return jdbc.update(updateDisplayOrderQuery, order, id);
	}

	@Override
	public int updateConfiguration(Long id, String configuration) {
		return jdbc.update(updateConfigurationQuery, configuration, id);
	}

	@Override
	public List<HomepageSection> findByPlatform(String platform) {
		return jdbc.query(findByPlatformQuery, ApplicationMapper.HOMEPAGE_SECTION, platform);
	}

	@Override
	public List<HomepageSection> findAllEnabled() {
		return jdbc.query(findAllEnabledQuery, ApplicationMapper.HOMEPAGE_SECTION);
	}
}
