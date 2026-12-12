package app.dao.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import app.dao.VendorProfileSummaryDao;
import app.repository.VendorProfileSummaryRepository;

@Repository
public class VendorProfileSummaryDaoImpl implements VendorProfileSummaryDao {

    private final VendorProfileSummaryRepository repository;

    public VendorProfileSummaryDaoImpl(
            VendorProfileSummaryRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Map<String, Object>> getLatestKyc() {
        return repository.getLatestKyc();
    }

    @Override
    public List<Map<String, Object>> getLatestGst() {
        return repository.getLatestGst();
    }

    @Override
    public List<Map<String, Object>> getLatestBank() {
        return repository.getLatestBank();
    }
}