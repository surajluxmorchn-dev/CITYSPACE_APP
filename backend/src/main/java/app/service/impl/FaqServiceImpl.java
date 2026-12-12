package app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.FaqDao;
import app.dto.FaqRequest;
import app.dto.FaqResponse;
import app.entity.Faq;
import app.service.FaqService;

@Service
public class FaqServiceImpl implements FaqService {

    private final FaqDao faqDao;

    public FaqServiceImpl(FaqDao faqDao) {
        this.faqDao = faqDao;
    }

    @Override
    public List<FaqResponse> getAllFaqs(String category, String status) {

        return faqDao.getAllFaqs(category, status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public FaqResponse getFaqById(Long id) {

        Faq faq = faqDao.getFaqById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "FAQ not found with ID: " + id));

        return mapToResponse(faq);
    }

    @Override
    @Transactional
    public FaqResponse createFaq(FaqRequest request) {

        validateRequest(request);

        Faq faq = new Faq();

        faq.setQuestion(request.getQuestion().trim());
        faq.setAnswer(request.getAnswer().trim());
        faq.setCategory(request.getCategory().trim().toUpperCase());
        faq.setStatus(
                request.getStatus() == null
                        || request.getStatus().isBlank()
                        ? "ACTIVE"
                        : request.getStatus().trim().toUpperCase());

        faq.setDisplayOrder(
                request.getDisplayOrder() == null
                        ? 0
                        : request.getDisplayOrder());

        return mapToResponse(faqDao.saveFaq(faq));
    }

    @Override
    @Transactional
    public FaqResponse updateFaq(Long id, FaqRequest request) {

        validateRequest(request);

        Faq faq = faqDao.getFaqById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "FAQ not found with ID: " + id));

        faq.setQuestion(request.getQuestion().trim());
        faq.setAnswer(request.getAnswer().trim());
        faq.setCategory(request.getCategory().trim().toUpperCase());

        if (request.getStatus() != null
                && !request.getStatus().isBlank()) {
            faq.setStatus(request.getStatus().trim().toUpperCase());
        }

        if (request.getDisplayOrder() != null) {
            faq.setDisplayOrder(request.getDisplayOrder());
        }

        return mapToResponse(faqDao.updateFaq(faq));
    }

    @Override
    @Transactional
    public void deleteFaq(Long id) {

        faqDao.getFaqById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "FAQ not found with ID: " + id));

        faqDao.deleteFaq(id);
    }

    private void validateRequest(FaqRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "FAQ request cannot be empty");
        }

        if (request.getQuestion() == null
                || request.getQuestion().isBlank()) {
            throw new IllegalArgumentException(
                    "Question is required");
        }

        if (request.getAnswer() == null
                || request.getAnswer().isBlank()) {
            throw new IllegalArgumentException(
                    "Answer is required");
        }

        if (request.getCategory() == null
                || request.getCategory().isBlank()) {
            throw new IllegalArgumentException(
                    "Category is required");
        }

        if (request.getDisplayOrder() != null
                && request.getDisplayOrder() < 0) {
            throw new IllegalArgumentException(
                    "Display order cannot be negative");
        }
    }

    private FaqResponse mapToResponse(Faq faq) {

        FaqResponse response = new FaqResponse();

        response.setId(faq.getId());
        response.setQuestion(faq.getQuestion());
        response.setAnswer(faq.getAnswer());
        response.setCategory(faq.getCategory());
        response.setStatus(faq.getStatus());
        response.setDisplayOrder(faq.getDisplayOrder());
        response.setCreatedAt(faq.getCreatedAt());
        response.setUpdatedAt(faq.getUpdatedAt());

        return response;
    }
}