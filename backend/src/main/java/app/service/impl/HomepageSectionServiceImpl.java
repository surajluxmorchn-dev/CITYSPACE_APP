package app.service.impl;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.exception.GlobalExceptionHandler.BadRequestException;
import app.exception.GlobalExceptionHandler.DuplicateResourceException;
import app.exception.GlobalExceptionHandler.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.HomepageSectionDao;
import app.dto.HomepageSectionRequest;
import app.dto.HomepageSectionResponse;
import app.entity.HomepageSection;
import app.mapper.ApplicationMapper;
import app.service.HomepageSectionService;

@Service
@Transactional
public class HomepageSectionServiceImpl implements HomepageSectionService {
	private final HomepageSectionDao dao;

	public HomepageSectionServiceImpl(HomepageSectionDao dao) {
		this.dao = dao;
	}

	@Override
	@Transactional(readOnly = true)
	public List<HomepageSectionResponse> getAllSections() {
		return dao.findAll().stream().map(ApplicationMapper::toHomepageSectionResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public HomepageSectionResponse getSectionById(Long id) {
		return response(find(id));
	}

	@Override
	public HomepageSectionResponse createSection(HomepageSectionRequest request) {
		validate(request);
		if (dao.existsBySectionKeyAndPlatform(request.getSectionKey().trim(), platform(request.getPlatform())))
			throw new DuplicateResourceException("Section already exists for this platform");
		HomepageSection section = new HomepageSection();
		ApplicationMapper.updateHomepageSection(section, request);
		return response(dao.save(section));
	}

	@Override
	public HomepageSectionResponse updateSection(Long id, HomepageSectionRequest request) {
		validate(request);
		HomepageSection section = find(id);
		if (dao.existsBySectionKeyAndPlatformAndIdNot(request.getSectionKey().trim(), platform(request.getPlatform()),
				id))
			throw new DuplicateResourceException("Section already exists for this platform");
		ApplicationMapper.updateHomepageSection(section, request);
		return response(dao.update(section));
	}

	@Override
	public HomepageSectionResponse updateStatus(Long id, Boolean enabled) {
		if (enabled == null)
			throw new BadRequestException("Enabled status is required");
		find(id);
		dao.updateStatus(id, enabled);
		return response(find(id));
	}

	@Override
	public List<HomepageSectionResponse> reorderSections(Map<Long, Integer> orders) {
		if (orders == null || orders.isEmpty())
			throw new BadRequestException("Section order details are required");
		for (var entry : orders.entrySet()) {
			if (entry.getValue() == null || entry.getValue() < 0)
				throw new BadRequestException("Invalid display order");
			find(entry.getKey());
			dao.updateDisplayOrder(entry.getKey(), entry.getValue());
		}
		return getAllSections();
	}

	@Override
	public HomepageSectionResponse updateConfiguration(Long id, String configuration) {
		if (configuration == null || configuration.isBlank())
			throw new BadRequestException("Configuration is required");
		find(id);
		dao.updateConfiguration(id, configuration);
		return response(find(id));
	}

	@Override
	@Transactional(readOnly = true)
	public List<HomepageSectionResponse> getPublicSections(String value) {
		return dao.findByPlatform(platform(value)).stream().map(ApplicationMapper::toHomepageSectionResponse).toList();
	}

	private HomepageSection find(Long id) {
		if (id == null || id <= 0)
			throw new BadRequestException("Invalid homepage section ID");
		return dao.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Homepage section not found with ID: " + id));
	}

	private HomepageSectionResponse response(HomepageSection section) {
		return ApplicationMapper.toHomepageSectionResponse(section);
	}

	private String platform(String value) {
		if (value == null || !Set.of("APP", "WEB", "APP_AND_WEB").contains(value.trim().toUpperCase(Locale.ROOT)))
			throw new BadRequestException("Platform must be APP, WEB or APP_AND_WEB");
		return value.trim().toUpperCase(Locale.ROOT);
	}

	private void validate(HomepageSectionRequest r) {
		if (r == null)
			throw new BadRequestException("Request body is required");
		field(r.getSectionKey(), "Section key", 100, true);
		field(r.getTitle(), "Title", 150, true);
		field(r.getSectionType(), "Section type", 100, true);
		field(r.getDisplayType(), "Display type", 50, true);
		field(r.getDescription(), "Description", 500, false);
		field(r.getContentSource(), "Content source", 100, false);
		platform(r.getPlatform());
		if (r.getDisplayOrder() != null && r.getDisplayOrder() < 0)
			throw new BadRequestException("Display order cannot be negative");
		if (r.getItemCount() != null && r.getItemCount() < 1)
			throw new BadRequestException("Item count must be at least 1");
	}

	private void field(String value, String name, int max, boolean required) {
		if (required && (value == null || value.isBlank()))
			throw new BadRequestException(name + " is required");
		if (value != null && (required ? value.trim() : value).length() > max)
			throw new BadRequestException(name + " cannot exceed " + max + " characters");
	}
}
