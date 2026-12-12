package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.VendorStatus;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "dining_registration")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiningRegistration {

    @Column(name = "category_id", length = 50)
    private String categoryId;

    @Id
    @Column(name = "vendor_id", length = 50)
    private String vendorId;

    @Column(name = "registration_type", length = 100)
    private String registrationType;

    @Column(name = "vendor_name", length = 150)
    private String vendorName;

    @Column(name = "vendor_contact", length = 20)
    private String vendorContact;

    @Column(name = "vendor_email", length = 150)
    private String vendorEmail;

    @Column(name = "business_name", length = 150)
    private String businessName;

    @Column(name = "business_type", length = 100)
    private String businessType;

    @Column(name = "air_conditioned")
    private Boolean airConditioned;

    @Column(name = "booking_charges", precision = 12, scale = 2)
    private BigDecimal bookingCharges;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "pin_code", length = 10)
    private String pinCode;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "food_preference", length = 100)
    private String foodPreference;

    @Column(name = "business_logo", length = 500)
    private String businessLogo;

    @Column(name = "agreement_accepted")
    private Boolean agreementAccepted;

    @Column(name = "terms_accepted")
    private Boolean termsAccepted;

    @Column(name = "privacy_policy_accepted")
    private Boolean privacyPolicyAccepted;

    @Enumerated(EnumType.STRING)
    @Column(name = "vendor_status", nullable = false, length = 20)
    private VendorStatus vendorStatus = VendorStatus.ACTIVE;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void beforeInsert() {

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;

        if (vendorStatus == null) {
            vendorStatus = VendorStatus.ACTIVE;
        }

        if (agreementAccepted == null) {
            agreementAccepted = false;
        }

        if (termsAccepted == null) {
            termsAccepted = false;
        }

        if (privacyPolicyAccepted == null) {
            privacyPolicyAccepted = false;
        }
    }

    @PreUpdate
    public void beforeUpdate() {
        updatedAt = LocalDateTime.now();
    }
}