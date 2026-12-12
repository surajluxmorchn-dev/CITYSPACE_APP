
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
@Table(name = "bank_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BankDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bank_id")
    private Long bankId;

    @Column(name = "vendor_id", nullable = false, length = 50)
    private String vendorId;

    @Column(name = "account_number", nullable = false, length = 30)
    private String accountNumber;

    @Column(name = "account_holder_name", nullable = false, length = 100)
    private String accountHolderName;

    @Column(name = "bank_name", nullable = false, length = 100)
    private String bankName;

    @Column(name = "ifsc_code", nullable = false, length = 11)
    private String ifscCode;

    @Column(name = "branch_address", length = 255)
    private String branchAddress;

    @Column(name = "bank_document_path", length = 500)
    private String bankDocumentPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "bank_document_status", length = 30)
    @ColumnDefault("'PENDING'")
    private DocumentStatus bankDocumentStatus = DocumentStatus.PENDING;

    @Column(name = "bank_document_remarks", length = 500)
    private String bankDocumentRemarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "bank_status", length = 30)
    private DocumentStatus bankStatus = DocumentStatus.PENDING;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
