package app.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "cs_report_export")
public class CsReportExport {
    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "report_name", nullable = false)
    private String reportName;

    @Column(nullable = false, length = 30)
    private String category;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    private String location;

    @Column(name = "vendor_id", length = 50)
    private String vendorId;

    @Column(nullable = false, length = 10)
    private String format;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] payload;

    @Column(name = "generated_on", insertable = false, updatable = false)
    private LocalDateTime generatedOn;
}