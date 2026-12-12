package app.service;

import app.dto.response.GlobalSearchResponse;

public interface SearchExperienceService {

    GlobalSearchResponse globalSearch(
            String keyword,
            int page,
            int size
    );
}