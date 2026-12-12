package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.DiningCategoryDao;
import app.dto.DiningCategoryResponse;
import app.mapper.DiningCategoryRowMapper;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class DiningCategoryDaoImpl implements DiningCategoryDao {

    private final JdbcTemplate jdbcTemplate;

    private final DiningCategoryRowMapper categoryRowMapper;

    // ==========================================
    // SQL QUERIES
    // ==========================================

    @Value("${dining.category.create}")
    private String createCategoryQuery;

    @Value("${dining.category.getById}")
    private String getCategoryByIdQuery;

    @Value("${dining.category.getByIdAndVendor}")
    private String getCategoryByIdAndVendorQuery;

    @Value("${dining.category.getByVendor}")
    private String getCategoriesByVendorQuery;

    @Value("${dining.category.getAll}")
    private String getAllCategoriesQuery;

    @Value("${dining.category.update}")
    private String updateCategoryQuery;

    @Value("${dining.category.delete}")
    private String deleteCategoryQuery;

    @Value("${dining.category.getLastId}")
    private String getLastCategoryIdSql;

    // ==========================================
    // 1. CREATE DINING CATEGORY
    // ==========================================

    @Override
    @Transactional
    public int createCategory(
            String categoryId,
            String vendorId,
            String parentCategory,
            String name,
            String description,
            String location,
            String image,
            String status) {

        return jdbcTemplate.update(
                createCategoryQuery,
                categoryId,
                vendorId,
                parentCategory,
                name,
                description,
                location,
                image,
                status
        );
    }

    // ==========================================
    // 2. GET CATEGORY BY ID
    // ==========================================

    @Override
    public DiningCategoryResponse getCategoryById(
            String categoryId) {

        List<DiningCategoryResponse> categories =
                jdbcTemplate.query(
                        getCategoryByIdQuery,
                        categoryRowMapper,
                        categoryId
                );

        return categories.isEmpty()
                ? null
                : categories.get(0);
    }

    // ==========================================
    // 3. GET CATEGORY BY ID AND VENDOR
    // ==========================================

    @Override
    public DiningCategoryResponse getCategoryByIdAndVendor(
            String categoryId,
            String vendorId) {

        List<DiningCategoryResponse> categories =
                jdbcTemplate.query(
                        getCategoryByIdAndVendorQuery,
                        categoryRowMapper,
                        categoryId,
                        vendorId
                );

        return categories.isEmpty()
                ? null
                : categories.get(0);
    }

    // ==========================================
    // 4. GET CATEGORIES BY VENDOR
    // ==========================================

    @Override
    public List<DiningCategoryResponse> getCategoriesByVendor(
            String vendorId) {

        return jdbcTemplate.query(
                getCategoriesByVendorQuery,
                categoryRowMapper,
                vendorId
        );
    }

    // ==========================================
    // 5. GET ALL DINING CATEGORIES
    // ==========================================

    @Override
    public List<DiningCategoryResponse> getAllCategories() {

        return jdbcTemplate.query(
                getAllCategoriesQuery,
                categoryRowMapper
        );
    }

    // ==========================================
    // 6. UPDATE DINING CATEGORY
    // ==========================================

    @Override
    @Transactional
    public int updateCategory(
            String categoryId,
            String vendorId,
            String name,
            String description,
            String location,
            String image,
            String status) {

        return jdbcTemplate.update(
                updateCategoryQuery,
                name,
                description,
                location,
                image,
                status,
                categoryId,
                vendorId
        );
    }

    // ==========================================
    // 7. DELETE DINING CATEGORY
    // ==========================================

    @Override
    @Transactional
    public int deleteCategory(String categoryId) {

        return jdbcTemplate.update(
                deleteCategoryQuery,
                categoryId
        );
    }

    // ==========================================
    // 8. GET LAST CATEGORY ID
    // ==========================================

    @Override
    public String getLastCategoryId() {

        List<String> ids = jdbcTemplate.query(
                getLastCategoryIdSql,
                (rs, rowNum) ->
                        rs.getString("category_id")
        );

        return ids.isEmpty()
                ? null
                : ids.get(0);
    }
}