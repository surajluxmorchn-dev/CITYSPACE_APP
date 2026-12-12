package app.dao;

import java.math.BigDecimal;
import java.util.List;

import app.dto.ProductUpdateRequest;
import app.dto.VendorRecordProjection;
import app.entity.StoreDetails;
import app.entity.StoreProduct;

public interface VendorDao {

    int addProduct(StoreProduct product);
    
    int updateProduct(
            String productId,
            ProductUpdateRequest request,
            String updatedBy);

    int addProductVariant(
            String productId,
            String variantId,
            String size,
            String color,
            String variantSku,
            BigDecimal variantPrice,
            Integer variantStock,
            String createdBy
    );
    
    StoreProduct getProductById(String productId);
    
    StoreDetails getStoreName(String storeId);

    int updateStoreName(
            String storeId,
            String storeName,
            String storeUrl,
            String updatedBy);
    
    StoreDetails getStoreLogo(String storeId);
    
    int updateStoreLogo(
            String storeId,
            String storeLogo,
            String updatedBy);
    
    StoreDetails getStoreDescription(String storeId);

    int updateStoreDescription(
            String storeId,
            String shortDescription,
            String aboutStore,
            String storeKeywords,
            String updatedBy);

    
    StoreDetails getStoreDetails(String storeId);
    
   List<VendorRecordProjection> findAllVendorRecords();

    List<VendorRecordProjection> searchVendorRecordsByName(String name);

    List<VendorRecordProjection> findVendorRecordsById(String vendorId);

    
}