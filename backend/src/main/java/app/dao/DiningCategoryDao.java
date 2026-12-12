package app.dao;

import java.util.List;

import app.dto.DiningCategoryResponse;

public interface DiningCategoryDao {

    int createCategory(
            String categoryId,
            String vendorId,
            String parentCategory,
            String name,
            String description,
            String location,
            String image,
            String status
    );

    DiningCategoryResponse getCategoryById(
            String categoryId
    );

    DiningCategoryResponse getCategoryByIdAndVendor(
            String categoryId,
            String vendorId
    );

    List<DiningCategoryResponse> getCategoriesByVendor(
            String vendorId
    );

    List<DiningCategoryResponse> getAllCategories();

    int updateCategory(
            String categoryId,
            String vendorId,
            String name,
            String description,
            String location,
            String image,
            String status
    );

    int deleteCategory(String categoryId);

    String getLastCategoryId();
}