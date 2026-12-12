package app.dao;

import app.entity.HomepageSection;
import java.util.*;

public interface HomepageSectionDao {
	List<HomepageSection> findAll();

	Optional<HomepageSection> findById(Long id);

	boolean existsBySectionKeyAndPlatform(String key, String platform);

	boolean existsBySectionKeyAndPlatformAndIdNot(String key, String platform, Long id);

	HomepageSection save(HomepageSection section);

	HomepageSection update(HomepageSection section);

	int updateStatus(Long id, Boolean enabled);

	int updateDisplayOrder(Long id, Integer order);

	int updateConfiguration(Long id, String configuration);

	List<HomepageSection> findByPlatform(String platform);

	List<HomepageSection> findAllEnabled();
}