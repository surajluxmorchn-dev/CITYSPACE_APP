package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.Faq;

public interface FaqDao {

    List<Faq> getAllFaqs(String category, String status);

    Optional<Faq> getFaqById(Long id);

    Faq saveFaq(Faq faq);

    Faq updateFaq(Faq faq);

    void deleteFaq(Long id);
}
