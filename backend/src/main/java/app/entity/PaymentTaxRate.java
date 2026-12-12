package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name = "payment_tax_rate")
public class PaymentTaxRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tax_rate_id")
    private Long taxRateId;

    @Column(name = "tax_name", nullable = false)
    private String taxName;

    @Column(name = "region", nullable = false)
    private String region;

    @Column(name = "tax_rate", precision = 10, scale = 4, nullable = false)
    private BigDecimal taxRate;

    @Column(name = "tax_type", nullable = false)
    private String taxType;

    @Column(name = "status", nullable = false)
    private Boolean status = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}