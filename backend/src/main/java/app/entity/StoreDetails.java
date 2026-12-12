
package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name = "store_details")
public class StoreDetails {

    private Long id;
    
    private String businessType;
    @Column(name = "store_description", columnDefinition = "TEXT")
    private String storeDescription;
    @Id
    @Column(name = "store_id")
    private String storeId;

    @Column(name = "vendor_id", nullable = false)
    private String vendorId;

    @Column(name = "store_name", nullable = false)
    private String storeName;

    @Column(name = "store_url")
    private String storeUrl;

    @Column(name = "store_logo")
    private String storeLogo;

    @Column(name = "short_description", length = 500)
    private String shortDescription;

    @Column(name = "about_store", columnDefinition = "TEXT")
    private String aboutStore;

    @Column(name = "store_keywords")
    private String storeKeywords;

    @Column(name = "store_location")
    private String storeLocation;

    @Column(name = "store_category")
    private String storeCategory;
    private String mainCategory;
	@JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "catalogue", columnDefinition = "JSON")
    private String subcategories;
    private String orderProcessingTime;
    private String returnPolicy;
    private String cancellationPolicy;
    private String giftWrapping;
    @Column(name = "street_address", length = 500)
    private String streetAddress;
    private String addressType;
    private String city;
    private String area;
    private String state;
    private String postalCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String workingDaysHours;
	
	 @Column(name = "offers")
    private String offers;

    @Column(name = "rating", nullable = false)
    private BigDecimal rating;

    @Column(name = "review_count", nullable = false)
    private Integer reviewCount;

    @Column(name = "rating_details")
    private String ratingDetails;

    @Column(name = "status", nullable = false)
    private String status;
	
	@Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;
	
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVendorId() { return vendorId; }
    public void setVendorId(String vendorId) { this.vendorId = vendorId; }

    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }

    public String getBusinessType() { return businessType; }
    public void setBusinessType(String businessType) { this.businessType = businessType; }

    public String getStoreDescription() { return storeDescription; }
    public void setStoreDescription(String storeDescription) { this.storeDescription = storeDescription; }

    public String getStoreCategory() { return storeCategory; }
    public void setStoreCategory(String storeCategory) { this.storeCategory = storeCategory; }

    public String getMainCategory() { return mainCategory; }
    public void setMainCategory(String mainCategory) { this.mainCategory = mainCategory; }

    public String getSubcategories() { return subcategories; }
    public void setSubcategories(String subcategories) { this.subcategories = subcategories; }

    public String getOrderProcessingTime() { return orderProcessingTime; }
    public void setOrderProcessingTime(String orderProcessingTime) { this.orderProcessingTime = orderProcessingTime; }

    public String getReturnPolicy() { return returnPolicy; }
    public void setReturnPolicy(String returnPolicy) { this.returnPolicy = returnPolicy; }

    public String getCancellationPolicy() { return cancellationPolicy; }
    public void setCancellationPolicy(String cancellationPolicy) { this.cancellationPolicy = cancellationPolicy; }

    public String getGiftWrapping() { return giftWrapping; }
    public void setGiftWrapping(String giftWrapping) { this.giftWrapping = giftWrapping; }

    public String getStreetAddress() { return streetAddress; }
    public void setStreetAddress(String streetAddress) { this.streetAddress = streetAddress; }

    public String getAddressType() { return addressType; }
    public void setAddressType(String addressType) { this.addressType = addressType; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    public String getWorkingDaysHours() { return workingDaysHours; }
    public void setWorkingDaysHours(String workingDaysHours) { this.workingDaysHours = workingDaysHours; }
	public void setPinCode(String string) {
		// TODO Auto-generated method stub
		
	}
	public void setWeeklyAvailability(String string) {
		// TODO Auto-generated method stub
		
	}
}

