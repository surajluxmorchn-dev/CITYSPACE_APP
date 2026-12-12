package app.service.impl;

import java.math.BigDecimal;
import app.dao.PaymentDao;
import app.dto.FailedPaymentError;
import app.dto.FailedPaymentInsight;
import app.dto.FailedPaymentLogDTO;
import app.dto.FailedPaymentRecove;
import app.dto.FailedPaymentSummary;
import app.dto.FailedPaymentTrend;
import app.dto.GatewayAnalytics;
import app.dto.PaginatedResponseDTO;
import app.dto.PaymentRequest;
import app.dto.PaymentResponse;
import app.dto.SuccessfulPaymentLogDTO;
import app.dto.SuccessfulPaymentMethodDTO;
import app.dto.SuccessfulPaymentSummary;
import app.dto.SuccessfulPaymentTrend;
import app.dto.TransactionLogDTO;
import app.dto.TransactionSummary;
import app.dto.TransactionTrend;

import java.math.RoundingMode;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

import app.service.PaymentService;
import jakarta.validation.Valid;


@Service
public class PaymentServiceImpl implements PaymentService { 

	private final PaymentDao paymentDao;

    public PaymentServiceImpl(PaymentDao paymentDao) {
        this.paymentDao = paymentDao;
    }

    public TransactionSummary getTransactionSummary() {

        TransactionSummary summary =
                paymentDao.getTransactionSummary();

        Long currentTransactions = summary.getCurrentTransactions();
        Long currentSuccessful = summary.getCurrentSuccessful();
        Long previousTransactions = summary.getPreviousTransactions();
        Long previousSuccessful = summary.getPreviousSuccessful();

        BigDecimal currentRate = calculateRate(currentSuccessful, currentTransactions);
        BigDecimal previousRate = calculateRate(previousSuccessful, previousTransactions);
        summary.setCurrentSuccessRate(currentRate);
        summary.setPreviousSuccessRate(previousRate);
        return summary;
    }
    
    private BigDecimal calculateRate(Long successful, Long total) {
        if (successful == null || total == null || total == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(successful)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    public List<TransactionTrend> getTransactionTrends(LocalDate startDate, LocalDate endDate) {

        return paymentDao.getTransactionTrends(startDate, endDate);

    }
    public List<GatewayAnalytics> getGatewayAnalytics() {

        return paymentDao.getGatewayAnalytics();

    }
//                                PAGINATION RESPONSE
    public PaginatedResponseDTO<TransactionLogDTO> getTransactions(
            String search,
            String status,
            String gateway,
            String paymentMethod,
            LocalDate startDate,
            LocalDate endDate,
            int page,
            int size,
            String sortBy,
            String sortDirection) {

        List<TransactionLogDTO> transactions =
                paymentDao.getTransactions(
                        search, status, gateway, paymentMethod,
                        startDate, endDate, page, size, sortBy, sortDirection);

        long totalElements = paymentDao.getTransactionCount(
                search, status, gateway, paymentMethod,
                startDate, endDate);

        int totalPages = (int) Math.ceil((double) totalElements / size);

        PaginatedResponseDTO<TransactionLogDTO> response =
                new PaginatedResponseDTO<>();

        response.setContent(transactions);
        response.setPage(page);
        response.setSize(size);
        response.setTotalElements(totalElements);
        response.setTotalPages(totalPages);
        response.setFirst(page == 0);
        response.setLast(page >= totalPages - 1);

        return response;
    }
//                                  SUCCESSFUL PAYMENT SUMMARY     
    public SuccessfulPaymentSummary getSuccessfulPaymentSummary() {

        SuccessfulPaymentSummary summary =
                paymentDao.getSuccessfulPaymentSummary();

        BigDecimal growthPercentage =
                paymentDao.getSuccessfulPaymentGrowthPercentage();


        return summary;
    }
    
    public List<SuccessfulPaymentTrend> getSuccessfulPaymentTrends(
            LocalDate startDate,
            LocalDate endDate) {

        return paymentDao.getSuccessfulPaymentTrends(startDate, endDate);
    }
    
    public List<SuccessfulPaymentMethodDTO> getSuccessfulPaymentMethods() {

        return paymentDao.getSuccessfulPaymentMethods();
    }
    
    public List<SuccessfulPaymentLogDTO> getSuccessfulPayments(
            int page,
            int size) {

        return paymentDao.getSuccessfulPayments(page, size);
    }
    
    public PaginatedResponseDTO<SuccessfulPaymentLogDTO> getSuccessfulPaymentsPaginated(
            int page,
            int size,
            String transactionId,
            String customerName,
            String paymentMethod,
            String gateway,
            String sortBy,
            String sortDirection) {

        List<SuccessfulPaymentLogDTO> payments =
                paymentDao.getSuccessfulPayments(
                        page, size,
                        transactionId, customerName,
                        paymentMethod, gateway,
                        sortBy, sortDirection);

        long totalElements =
                paymentDao.getSuccessfulPaymentCount(
                        transactionId, customerName, paymentMethod, gateway);

        return new PaginatedResponseDTO<>(payments, page, size, totalElements);
    }
    
    public FailedPaymentSummary getFailedPaymentSummary() {
        return paymentDao.getFailedPaymentSummary();
    }
    public PaginatedResponseDTO<FailedPaymentLogDTO> getFailedPaymentsPaginated(
            int page,
            int size,
            String transactionId,
            String customerName,
            String gateway,
            String paymentMethod,
            String startDate,
            String endDate,
            String sortBy,
            String sortDirection) {

        List<FailedPaymentLogDTO> payments =
                paymentDao.getFailedPayments(
                        page, size,
                        transactionId, customerName,
                        gateway, paymentMethod,
                        startDate, endDate,
                        sortBy, sortDirection);

        long totalElements = paymentDao.getFailedPaymentCount(
                transactionId,
                customerName,
                gateway,
                paymentMethod,
                startDate,
                endDate
        );

        return new PaginatedResponseDTO<>(payments, page, size, totalElements);
    }
    public List<FailedPaymentTrend> getFailedPaymentTrends(
            LocalDate startDate,
            LocalDate endDate) {

        return paymentDao.getFailedPaymentTrends(startDate, endDate);
    }
    public List<FailedPaymentError> getFailedPaymentErrors(
            LocalDate startDate, LocalDate endDate) {

        return paymentDao.getFailedPaymentErrors(startDate, endDate);
    }
    public List<FailedPaymentInsight> getFailedPaymentInsights() {
        return paymentDao.getFailedPaymentInsights();
    }
    public FailedPaymentRecove getFailedPaymentRecovery() {
        return paymentDao.getFailedPaymentRecovery();
    }
    
    public String exportFailedPaymentsCsv(
            String transactionId,
            String customerName,
            String gateway,
            String paymentMethod,
            String startDate,
            String endDate) {

        return paymentDao.exportFailedPaymentsCsv(
                transactionId,
                customerName,
                gateway,
                paymentMethod,
                startDate,
                endDate
        );
    }
    public String exportSuccessfulPaymentsCsv(
            String transactionId,
            String customerName,
            String paymentMethod,
            String gateway) {

        List<SuccessfulPaymentLogDTO> payments =
                paymentDao.getSuccessfulPaymentsForExport(
                        transactionId,
                        customerName,
                        paymentMethod,
                        gateway
                );

        StringBuilder csv = new StringBuilder();

        csv.append("Transaction ID,Order ID,Customer Name,Payment Method,Gateway,Amount,Currency,Status,Payment Date\n");

        for (SuccessfulPaymentLogDTO payment : payments) {

            csv.append(csvEscape(payment.getTransactionId())).append(",");
            csv.append(csvEscape(payment.getOrderId())).append(",");
            csv.append(csvEscape(payment.getCustomerName())).append(",");
            csv.append(csvEscape(payment.getPaymentMethod())).append(",");
            csv.append(csvEscape(payment.getGateway())).append(",");
            csv.append(csvEscape(payment.getAmount())).append(",");
            csv.append(csvEscape(payment.getCurrency())).append(",");
            csv.append(csvEscape(payment.getStatus())).append(",");
            csv.append(csvEscape(payment.getPaymentDate())).append("\n");
        }

        return csv.toString();
    }

    private String csvEscape(Object value) {

        if (value == null) {
            return "";
        }

        String text = value.toString().replace("\"", "\"\"");

        return "\"" + text + "\"";
    }

	public PaymentResponse makePayment(@Valid PaymentRequest request) {
		// TODO Auto-generated method stub
		return null;
	}
    }
 