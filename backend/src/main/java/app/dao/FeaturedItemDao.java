package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.FeaturedItem;

public interface FeaturedItemDao {

    List<FeaturedItem> getAllFeaturedItems(
            String category, String regionId, String search);

    Optional<FeaturedItem> getFeaturedItemById(Long id);

    FeaturedItem saveFeaturedItem(FeaturedItem featuredItem);

    FeaturedItem updateFeaturedItem(FeaturedItem featuredItem);

    void deleteFeaturedItem(Long id);

    long countFeaturedItems(String category, String regionId);

    boolean existsByListingIdAndCategoryAndRegionId(
            String listingId, String category, String regionId);

    List<FeaturedItem> getFeaturedItemsPreview(
            String category,
            String regionId,
            int displayCount);
}