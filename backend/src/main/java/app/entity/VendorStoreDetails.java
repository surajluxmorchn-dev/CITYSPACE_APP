package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "vendor_store_details")
public class VendorStoreDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vendor_id", nullable = false, unique = true, length = 50)
    private String vendorId;

    @Column(name = "store_name", length = 200)
    private String storeName;

    @Column(name = "business_type", length = 500)
    private String businessType;

    @Column(name = "store_description", columnDefinition = "TEXT")
    private String storeDescription;

    @Column(name = "store_category", length = 150)
    private String storeCategory;

    @Column(name = "main_category", length = 150)
    private String mainCategory;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "subcategories", columnDefinition = "JSON")
    private List<String> subcategories;

    @Column(name = "order_processing_time", length = 100)
    private String orderProcessingTime;

    @Column(name = "return_policy", length = 255)
    private String returnPolicy;

    @Column(name = "cancellation_policy", columnDefinition = "TEXT")
    private String cancellationPolicy;

    @Column(name = "gift_wrapping", length = 100)
    private String giftWrapping;

    @Column(name = "street_address", length = 500)
    private String streetAddress;

    @Column(name = "address_type", length = 100)
    private String addressType;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "area", length = 150)
    private String area;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "working_days_hours", columnDefinition = "JSON")
    private Map<String, Object> workingDaysHours;

    @Column(name = "store_logo", columnDefinition = "LONGTEXT")
    private String storeLogo;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}
