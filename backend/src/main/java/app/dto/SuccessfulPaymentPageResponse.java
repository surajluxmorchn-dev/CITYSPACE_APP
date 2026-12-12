package app.dto;

import java.util.List;

import lombok.Data;

@Data
public class SuccessfulPaymentPageResponse {

    private List<SuccessfulPayment> payments;

    private Long totalRecords;

    private Integer currentPage;

    private Integer pageSize;

    private Integer totalPages;
}