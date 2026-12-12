package app.dto;

import java.util.List;

import lombok.Data;

@Data
public class AdminUserPaymentHistoryResponse {

    private String userId;

    private Long totalTransactions;

    private Long successfulPayments;

    private Long pendingPayments;

    private Long failedPayments;

    private List<AdminPaymentHistoryResponse> payments;
}