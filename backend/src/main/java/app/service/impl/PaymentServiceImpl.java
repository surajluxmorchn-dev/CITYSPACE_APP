package app.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.dao.EmptyResultDataAccessException;
import app.dao.BookingDao;
import app.dao.PaymentDao;
import app.dto.BookingCartItem;
import app.dto.DirectBookingProduct;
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

import app.service.PaymentService;
import app.service.UserPaymentService;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;


@Service
public class PaymentServiceImpl implements PaymentService { 

	private final PaymentDao paymentDao;
    private final BookingDao bookingDao;
    private final UserPaymentService userPaymentService;

    public PaymentServiceImpl(
            PaymentDao paymentDao,
            BookingDao bookingDao,
            UserPaymentService userPaymentService) {
        this.paymentDao = paymentDao;
        this.bookingDao = bookingDao;
        this.userPaymentService = userPaymentService;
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

    @Transactional
	public PaymentResponse makePayment(@Valid PaymentRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Payment request is required");
        }

        String userId = requireValue(request.getUserId(), "User ID");
        String checkoutType = request.getCheckoutType() == null
                ? "CART"
                : request.getCheckoutType().trim().toUpperCase(Locale.ROOT);
        if (!List.of("CART", "DIRECT").contains(checkoutType)) {
            throw new IllegalArgumentException("Unsupported checkout type");
        }

        String paymentMethod = requireValue(
                request.getPaymentMethod(), "Payment method")
                .toUpperCase(Locale.ROOT);
        if (!List.of("UPI", "CARD", "NET_BANKING", "COD")
                .contains(paymentMethod)) {
            throw new IllegalArgumentException("Unsupported payment method");
        }

        validateDeliveryDetails(request);

        List<BookingCartItem> items = checkoutType.equals("DIRECT")
                ? getDirectBookingItem(request)
                : bookingDao.getCartItemsForBooking(userId);
        if (items.isEmpty()) {
            throw new IllegalArgumentException("The store cart is empty");
        }

        BigDecimal bookingAmount = BigDecimal.ZERO;
        for (BookingCartItem item : items) {
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new IllegalArgumentException(
                        "Product quantity must be greater than zero");
            }
            if (item.getProductPrice() == null
                    || item.getProductPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Product price is invalid");
            }
            if (item.getAvailableQuantity() == null
                    || item.getAvailableQuantity() < item.getQuantity()) {
                throw new IllegalArgumentException(
                        "Requested product quantity is not available");
            }
            if (item.getVendorId() == null || item.getVendorId().isBlank()) {
                throw new IllegalStateException(
                        "A store product is not linked to a vendor");
            }
            bookingAmount = bookingAmount.add(
                    item.getProductPrice().multiply(
                            BigDecimal.valueOf(item.getQuantity())));
        }

        bookingAmount = bookingAmount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal gstPercentage = BigDecimal.valueOf(18);
        BigDecimal gstAmount = bookingAmount
                .multiply(gstPercentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal convenienceFee = BigDecimal.valueOf(50);
        BigDecimal totalAmount = bookingAmount
                .add(gstAmount)
                .add(convenienceFee);

        String bookingId = "BOOK-" + (checkoutType.equals("DIRECT")
                ? "DIR-" : "CART-")
                + UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase(Locale.ROOT);

        bookingDao.createBooking(bookingId, userId, totalAmount);
        bookingDao.updateBookingStatus(bookingId, "PENDING");
        for (BookingCartItem item : items) {
            BigDecimal itemTotal = item.getProductPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            bookingDao.createBookingItem(
                    UUID.randomUUID().toString(),
                    bookingId,
                    item.getProductId(),
                    item.getQuantity(),
                    item.getProductPrice(),
                    itemTotal,
                    userId);
        }
        bookingDao.saveDeliveryDetails(
                bookingId,
                request.getRecipientName().trim(),
                request.getPhoneNumber().trim(),
                request.getAddress().trim(),
                request.getCity().trim(),
                request.getState().trim(),
                request.getPincode().trim(),
                userId);

        PaymentResponse response;
        if ("COD".equals(paymentMethod)) {
            bookingDao.updateBookingStatus(bookingId, "CONFIRMED");
            createVendorOrders(bookingId);
            if ("CART".equals(checkoutType)) {
                bookingDao.clearCart(userId);
            }

            response = new PaymentResponse();
            response.setBookingId(bookingId);
            response.setPaymentStatus("PENDING");
            response.setAmount(totalAmount
                    .multiply(BigDecimal.valueOf(100))
                    .longValueExact());
            response.setCurrency("INR");
            response.setMessage(
                    "Order placed. Payment is due on delivery.");
        } else {
            response = userPaymentService.createPaymentOrder(
                    bookingId, userId);
            response.setMessage("Complete Razorpay checkout to confirm your order.");
        }

        response.setBookingAmount(bookingAmount);
        response.setGstPercentage(gstPercentage);
        response.setGstAmount(gstAmount);
        response.setConvenienceFee(convenienceFee);
        response.setTotalAmount(totalAmount);
        response.setPaymentMethod(paymentMethod);
        return response;
	}

    private List<BookingCartItem> getDirectBookingItem(
            PaymentRequest request) {
        String productId = requireValue(
                request.getProductId(), "Product ID");
        Integer quantity = request.getQuantity();
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Product quantity must be greater than zero");
        }

        DirectBookingProduct product;
        try {
            product = bookingDao.getProductForBooking(productId);
        } catch (EmptyResultDataAccessException exception) {
            throw new IllegalArgumentException(
                    "Product not found or unavailable", exception);
        }

        BookingCartItem item = new BookingCartItem();
        item.setProductId(product.getProductId());
        item.setProductName(product.getProductName());
        item.setVendorId(product.getVendorId());
        item.setQuantity(quantity);
        item.setProductPrice(product.getProductPrice());
        item.setAvailableQuantity(product.getAvailableQuantity());
        List<BookingCartItem> items = new ArrayList<>();
        items.add(item);
        return items;
    }

    private void createVendorOrders(String bookingId) {
        if (bookingDao.createVendorOrdersForBooking(bookingId) <= 0) {
            throw new IllegalStateException(
                    "No vendor orders were created for store booking "
                            + bookingId);
        }
    }

    private void validateDeliveryDetails(PaymentRequest request) {
        requireValue(request.getRecipientName(), "Recipient name");
        requireValue(request.getPhoneNumber(), "Phone number");
        requireValue(request.getAddress(), "Delivery address");
        requireValue(request.getCity(), "City");
        requireValue(request.getState(), "State");
        String pincode = requireValue(request.getPincode(), "Pincode");
        if (!request.getPhoneNumber().trim().matches("\\d{10}")
                || !pincode.matches("\\d{6}")) {
            throw new IllegalArgumentException(
                    "Enter a valid 10-digit phone number and 6-digit pincode");
        }
    }

    private String requireValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }
    }
 