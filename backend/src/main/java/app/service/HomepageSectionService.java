package app.service;
import java.util.List;
import java.util.Map;

import app.dto.HomepageSectionRequest;
import app.dto.HomepageSectionResponse;
public interface HomepageSectionService {
    List<HomepageSectionResponse> getAllSections();
    HomepageSectionResponse getSectionById(Long id);
    HomepageSectionResponse createSection(HomepageSectionRequest request);
    HomepageSectionResponse updateSection(Long id, HomepageSectionRequest request);
    HomepageSectionResponse updateStatus(Long id, Boolean enabled);
    List<HomepageSectionResponse> reorderSections(Map<Long, Integer> orders);
    HomepageSectionResponse updateConfiguration(Long id, String configuration);
    List<HomepageSectionResponse> getPublicSections(String platform);
}
