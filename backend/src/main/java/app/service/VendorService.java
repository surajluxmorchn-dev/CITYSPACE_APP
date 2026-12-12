package app.service;

import java.util.List;

import app.dto.DocumentVendorInfoDto;
import app.dto.ProductRequest;
import app.dto.ProductUpdateRequest;
import app.dto.StoreDescriptionResponse;
import app.dto.StoreDescriptionUpdateRequest;
import app.dto.StoreLogoResponse;
import app.dto.StoreLogoUpdateRequest;
import app.dto.StoreNameResponse;
import app.dto.StoreNameUpdateRequest;

import app.entity.StoreDetails;
import app.entity.StoreProduct;

public interface VendorService {

    // PRODUCT MANAGEMENT

    StoreProduct addProduct(
            ProductRequest productRequest
    );

    StoreProduct updateProduct(
            String productId,
            ProductUpdateRequest request
    );

    // STORE DETAILS

    StoreDetails getStoreDetails(
            String storeId
    );

    // STORE NAME

    StoreNameResponse getStoreName(
            String storeId
    );

    StoreNameResponse updateStoreName(
            String storeId,
            StoreNameUpdateRequest request
    );

    // STORE LOGO

    StoreLogoResponse getStoreLogo(
            String storeId
    );

    StoreLogoResponse updateStoreLogo(
            String storeId,
            StoreLogoUpdateRequest request
    );

    // STORE DESCRIPTION

    StoreDescriptionResponse getStoreDescription(
            String storeId
    );

    StoreDescriptionResponse updateStoreDescription(
            String storeId,
            StoreDescriptionUpdateRequest request
    );

    // ADMIN DOCUMENT VERIFICATION

    List<DocumentVendorInfoDto> getVendors();

    List<DocumentVendorInfoDto> searchVendors(
            String vendorName,
            String vendorId
    );

    DocumentVendorInfoDto getVendor(
            String vendorId
    );
}