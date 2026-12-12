package app.service;

import java.util.List;

import app.dto.FaqRequest;
import app.dto.FaqResponse;

public interface FaqService {

    List<FaqResponse> getAllFaqs(String category, String status);

    FaqResponse getFaqById(Long id);

    FaqResponse createFaq(FaqRequest request);

    FaqResponse updateFaq(Long id, FaqRequest request);

    void deleteFaq(Long id);
}