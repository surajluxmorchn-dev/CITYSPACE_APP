
package app.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

import app.util.DocumentStatus;


@Entity
@Table(name = "vendor_kyc_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorKycDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kyc_id")
    private Long kycId;

    @Column(name = "vendor_id", nullable = false, length = 50)
    private String vendorId;

    @Column(name = "aadhaar_number_encrypted",
            nullable = false, length = 512)
    private String aadhaarNumberEncrypted;

    @Column(name = "aadhaar_name",
            nullable = false, length = 100)
    private String aadhaarName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "aadhaar_front_path", length = 500)
    private String aadhaarFrontPath;

    @Column(name = "aadhaar_back_path", length = 500)
    private String aadhaarBackPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "aadhaar_front_status", length = 30)
    @ColumnDefault("'PENDING'")
    private DocumentStatus aadhaarFrontStatus = DocumentStatus.PENDING;

    @Column(name = "aadhaar_front_remarks", length = 500)
    private String aadhaarFrontRemarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "aadhaar_back_status", length = 30)
    @ColumnDefault("'PENDING'")
    private DocumentStatus aadhaarBackStatus = DocumentStatus.PENDING;

    @Column(name = "aadhaar_back_remarks", length = 500)
    private String aadhaarBackRemarks;

    @Column(name = "pan_number_encrypted",
            nullable = false, length = 512)
    private String panNumberEncrypted;

    @Column(name = "pan_name",
            nullable = false, length = 100)
    private String panName;

    @Column(name = "pan_document_path", length = 500)
    private String panDocumentPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "pan_document_status", length = 30)
    @ColumnDefault("'PENDING'")
    private DocumentStatus panDocumentStatus = DocumentStatus.PENDING;

    @Column(name = "pan_document_remarks", length = 500)
    private String panDocumentRemarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", length = 30)
    private DocumentStatus kycStatus = DocumentStatus.PENDING;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
