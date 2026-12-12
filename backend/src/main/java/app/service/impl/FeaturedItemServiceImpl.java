
package app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.FeaturedItemDao;
import app.dto.FeaturedItemRequest;
import app.dto.FeaturedItemResponse;
import app.entity.FeaturedItem;
import app.service.FeaturedItemService;

@Service
public class FeaturedItemServiceImpl implements FeaturedItemService {

    private final FeaturedItemDao featuredItemDao;

    public FeaturedItemServiceImpl(FeaturedItemDao featuredItemDao) {
        this.featuredItemDao = featuredItemDao;
    }

    @Override
    public List<FeaturedItemResponse> getAllFeaturedItems(
            String category, String regionId, String search) {

        String normalizedCategory = category == null
                ? null : category.trim().toUpperCase();

        return featuredItemDao.getAllFeaturedItems(
                normalizedCategory, regionId, search)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public FeaturedItemResponse getFeaturedItemById(Long id) {

        FeaturedItem item = featuredItemDao.getFeaturedItemById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Featured item not found: " + id));

        return mapToResponse(item);
    }

    @Override
    @Transactional
    public FeaturedItemResponse addFeaturedItem(FeaturedItemRequest request) {

        validateRequest(request);

        String category = request.getCategory().trim().toUpperCase();
        String regionId = request.getRegionId().trim();
        String listingId = request.getListingId().trim();

        if (featuredItemDao.existsByListingIdAndCategoryAndRegionId(
                listingId, category, regionId)) {
            throw new IllegalArgumentException(
                    "This listing is already featured");
        }

        long count = featuredItemDao.countFeaturedItems(category, regionId);

        if (count >= 6) {
            throw new IllegalArgumentException(
                    "Maximum 6 featured items allowed per category and region");
        }

        FeaturedItem item = new FeaturedItem();

        item.setListingId(listingId);
        item.setCategory(category);
        item.setRegionId(regionId);
        item.setPriorityOrder(
                request.getPriorityOrder() != null
                        ? request.getPriorityOrder()
                        : (int) count + 1);
        item.setIsPinned(Boolean.TRUE.equals(request.getIsPinned()));
        item.setIsSponsored(Boolean.TRUE.equals(request.getIsSponsored()));
        item.setStatus("ACTIVE");

        return mapToResponse(featuredItemDao.saveFeaturedItem(item));
    }

    @Override
    @Transactional
    public FeaturedItemResponse updateFeaturedItem(
            Long id, FeaturedItemRequest request) {

        FeaturedItem item = featuredItemDao.getFeaturedItemById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Featured item not found: " + id));

        if (request.getPriorityOrder() != null) {
            if (request.getPriorityOrder() < 1
                    || request.getPriorityOrder() > 6) {
                throw new IllegalArgumentException(
                        "Priority order must be between 1 and 6");
            }
            item.setPriorityOrder(request.getPriorityOrder());
        }

        if (request.getIsPinned() != null) {
            item.setIsPinned(request.getIsPinned());
        }

        if (request.getIsSponsored() != null) {
            item.setIsSponsored(request.getIsSponsored());
        }

        return mapToResponse(featuredItemDao.updateFeaturedItem(item));
    }

    @Override
    @Transactional
    public void deleteFeaturedItem(Long id) {

        FeaturedItem item = featuredItemDao.getFeaturedItemById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Featured item not found: " + id));

        featuredItemDao.deleteFeaturedItem(id);

        List<FeaturedItem> remainingItems =
                featuredItemDao.getAllFeaturedItems(
                        item.getCategory(), item.getRegionId(), null);

        int priority = 1;

        for (FeaturedItem remaining : remainingItems) {
            remaining.setPriorityOrder(priority++);
            featuredItemDao.updateFeaturedItem(remaining);
        }
    }

    private void validateRequest(FeaturedItemRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Featured item request is required");
        }

        if (request.getListingId() == null
                || request.getListingId().isBlank()) {
            throw new IllegalArgumentException("Listing ID is required");
        }

        if (request.getCategory() == null
                || !List.of("TURFS", "DINING", "EVENTS", "ACTIVITIES")
                        .contains(request.getCategory().trim().toUpperCase())) {
            throw new IllegalArgumentException("Invalid featured category");
        }

        if (request.getRegionId() == null
                || request.getRegionId().isBlank()) {
            throw new IllegalArgumentException("Region ID is required");
        }

        if (request.getPriorityOrder() != null
                && (request.getPriorityOrder() < 1
                        || request.getPriorityOrder() > 6)) {
            throw new IllegalArgumentException(
                    "Priority order must be between 1 and 6");
        }
    }

    private FeaturedItemResponse mapToResponse(FeaturedItem item) {

        FeaturedItemResponse response = new FeaturedItemResponse();

        response.setId(item.getId());
        response.setListingId(item.getListingId());
        response.setCategory(item.getCategory());
        response.setRegionId(item.getRegionId());
        response.setPriorityOrder(item.getPriorityOrder());
        response.setIsPinned(item.getIsPinned());
        response.setIsSponsored(item.getIsSponsored());
        response.setStatus(item.getStatus());
        response.setCreatedAt(item.getCreatedAt());
        response.setUpdatedAt(item.getUpdatedAt());

        return response;
    }
}
