
package app.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.ColumnDefault;

import app.util.DocumentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Entity
@Table(name = "gst_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GstDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "gst_id")
    private Long gstId;

    @Column(name = "vendor_id", nullable = false, length = 50)
    private String vendorId;

    @Column(name = "gst_number", nullable = false, length = 15)
    private String gstNumber;

    @Column(name = "legal_name", nullable = false, length = 150)
    private String legalName;

    @Column(name = "business_type", length = 100)
    private String businessType;

    @Column(name = "registration_number", length = 50)
    private String registrationNumber;

    @Column(name = "business_address", length = 500)
    private String businessAddress;

    @Column(name = "gst_certificate_path", length = 500)
    private String gstCertificatePath;

    @Enumerated(EnumType.STRING)
    @Column(name = "gst_document_status", length = 30)
    @ColumnDefault("'PENDING'")
    private DocumentStatus gstDocumentStatus = DocumentStatus.PENDING;

    @Column(name = "gst_document_remarks", length = 500)
    private String gstDocumentRemarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "gst_status", length = 30)
    private DocumentStatus gstStatus = DocumentStatus.PENDING;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
