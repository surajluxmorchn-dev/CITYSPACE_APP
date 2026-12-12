package app.service;

import java.util.List;

import app.dto.FeaturedItemRequest;
import app.dto.FeaturedItemResponse;

public interface FeaturedItemService {

    List<FeaturedItemResponse> getAllFeaturedItems(
            String category, String regionId, String search);

    FeaturedItemResponse getFeaturedItemById(Long id);

    FeaturedItemResponse addFeaturedItem(FeaturedItemRequest request);

    FeaturedItemResponse updateFeaturedItem(
            Long id, FeaturedItemRequest request);

    void deleteFeaturedItem(Long id);
}