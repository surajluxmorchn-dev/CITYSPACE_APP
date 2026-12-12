package app.dao.impl;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import app.dao.VendorDao;
import app.dto.ProductUpdateRequest;
import app.entity.StoreDetails;
import app.entity.StoreProduct;
import app.repository.VendorRepository;
import java.util.ArrayList;
import java.util.List;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;

import app.dto.VendorRecordProjection;
import app.mapper.ApplicationMapper;


@Component
public class VendorDaoImpl implements VendorDao {

    @Autowired
    private VendorRepository vendorRepository;
	
	@Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${vendor.records.kyc}")
    private String vendorKycQuery;

    @Value("${vendor.records.gst}")
    private String vendorGstQuery;

    @Value("${vendor.records.bank}")
    private String vendorBankQuery;

    @Value("${vendor.records.master}")
    private String vendorMasterQuery;

    @Override
    public int addProduct(StoreProduct product) {
        return vendorRepository.addProduct(product);
    }

    @Override
    public int updateProduct(
            String productId,
            ProductUpdateRequest request,
            String updatedBy) {
        return vendorRepository.updateProduct(
                productId,
                request,
                updatedBy
        );
    }

    @Override
    public int addProductVariant(
            String productId,
            String variantId,
            String size,
            String color,
            String variantSku,
            BigDecimal variantPrice,
            Integer variantStock,
            String createdBy) {
        return vendorRepository.addProductVariant(
                productId,
                variantId,
                size,
                color,
                variantSku,
                variantPrice,
                variantStock,
                createdBy
        );
    }

    @Override
    public StoreProduct getProductById(String productId) {
        return vendorRepository.getProductById(productId);
    }

    @Override
    public StoreDetails getStoreDetails(String storeId) {
        return vendorRepository.getStoreDetails(storeId);
    }

    @Override
    public StoreDetails getStoreName(String storeId) {
        return vendorRepository.getStoreDetails(storeId);
    }

    @Override
    public int updateStoreName(
            String storeId,
            String storeName,
            String storeUrl,
            String updatedBy) {
        return vendorRepository.updateStoreName(
                storeId,
                storeName,
                storeUrl,
                updatedBy
        );
    }

    @Override
    public StoreDetails getStoreLogo(String storeId) {
        return vendorRepository.getStoreLogo(storeId);
    }

    @Override
    public int updateStoreLogo(
            String storeId,
            String storeLogo,
            String updatedBy) {
        return vendorRepository.updateStoreLogo(
                storeId,
                storeLogo,
                updatedBy
        );
    }

    @Override
    public StoreDetails getStoreDescription(String storeId) {
        return vendorRepository.getStoreDescription(storeId);
    }

    @Override
    public int updateStoreDescription(
            String storeId,
            String shortDescription,
            String aboutStore,
            String storeKeywords,
            String updatedBy) {
        return vendorRepository.updateStoreDescription(
                storeId,
                shortDescription,
                aboutStore,
                storeKeywords,
                updatedBy
        );
    }
	
	    @Override
    public List<VendorRecordProjection> findAllVendorRecords() {
        return queryVendorRecords(null, null);
    }

    @Override
    public List<VendorRecordProjection> searchVendorRecordsByName(String name) {
        return queryVendorRecords(name, null);
    }

    @Override
    public List<VendorRecordProjection> findVendorRecordsById(String vendorId) {
        return queryVendorRecords(null, vendorId);
    }

    private List<VendorRecordProjection> queryVendorRecords(
            String name,
            String vendorId) {
        List<VendorRecordProjection> records = new ArrayList<>();
        addRecords(records, vendorKycQuery, name, vendorId);
        addRecords(records, vendorGstQuery, name, vendorId);
        addRecords(records, vendorBankQuery, name, vendorId);
        addRecords(records, vendorMasterQuery, name, vendorId);
        return records;
    }

    private void addRecords(
            List<VendorRecordProjection> records,
            String jpql,
            String name,
            String vendorId) {
        String namePattern = name == null
                ? null : name.toLowerCase(java.util.Locale.ROOT) + "%";
        records.addAll(jdbcTemplate.query(
                jpql,
                ApplicationMapper.VENDOR_RECORD,
                namePattern,
                namePattern,
                vendorId,
                vendorId));
    }
}

