package app.entity;

import java.time.LocalDateTime;

import app.util.VendorCategory;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vendor_review")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private Long reviewId;

    @Column(name = "vendor_id", nullable = false, length = 50)
    private String vendorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private VendorCategory category;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Min(1)
    @Max(5)
    @Column(name = "ratings", nullable = false)
    private Integer ratings;

    @Column(name = "review_comment", length = 1000)
    private String reviewComment;

    @Column(name = "review_date", nullable = false)
    private LocalDateTime reviewDate;

    @PrePersist
    public void beforeInsert() {

        if (reviewDate == null) {
            reviewDate = LocalDateTime.now();
        }
    }
}