package app.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dao.PaymentTaxRateDao;
import app.dto.PaymentTaxRateRequest;
import app.dto.PaymentTaxRateResponse;
import app.entity.PaymentTaxRate;
import app.service.PaymentTaxRateService;

@Service
public class PaymentTaxRateServiceImpl
        implements PaymentTaxRateService {

    @Autowired
    private PaymentTaxRateDao paymentTaxRateDao;

    // Fetch all tax rates
    @Override
    public List<PaymentTaxRateResponse> getAllTaxRates() {

        List<PaymentTaxRate> taxRates =
                paymentTaxRateDao.getAllTaxRates();

        return taxRates.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Fetch tax rate by ID
    @Override
    public PaymentTaxRateResponse getTaxRateById(Long taxRateId) {

        validateTaxRateId(taxRateId);

        PaymentTaxRate taxRate =
                paymentTaxRateDao.getTaxRateById(taxRateId);

        if (taxRate == null) {
            throw new IllegalStateException(
                    "Tax rate not found with ID: " + taxRateId);
        }

        return mapToResponse(taxRate);
    }

    // Create a new tax rate
    @Override
    public PaymentTaxRateResponse createTaxRate(
            PaymentTaxRateRequest request) {

        validateRequest(request);

        PaymentTaxRate taxRate = new PaymentTaxRate();

        taxRate.setTaxName(request.getTaxName().trim());
        taxRate.setRegion(request.getRegion().trim());
        taxRate.setTaxRate(request.getTaxRate());
        taxRate.setTaxType(request.getTaxType().toUpperCase());

        taxRate.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : true);

        taxRate.setCreatedAt(LocalDateTime.now());
        taxRate.setUpdatedAt(LocalDateTime.now());

        paymentTaxRateDao.insertTaxRate(taxRate);

        return mapToResponse(
                paymentTaxRateDao.getTaxRateById(
                        taxRate.getTaxRateId()));
    }

    // Update existing tax rate
    @Override
    public PaymentTaxRateResponse updateTaxRate(
            Long taxRateId,
            PaymentTaxRateRequest request) {

        validateTaxRateId(taxRateId);
        validateRequest(request);

        PaymentTaxRate existingTaxRate =
                paymentTaxRateDao.getTaxRateById(taxRateId);

        if (existingTaxRate == null) {
            throw new IllegalStateException(
                    "Tax rate not found with ID: " + taxRateId);
        }

        existingTaxRate.setTaxName(request.getTaxName().trim());
        existingTaxRate.setRegion(request.getRegion().trim());
        existingTaxRate.setTaxRate(request.getTaxRate());
        existingTaxRate.setTaxType(request.getTaxType().toUpperCase());

        if (request.getStatus() != null) {
            existingTaxRate.setStatus(request.getStatus());
        }

        existingTaxRate.setUpdatedAt(LocalDateTime.now());

        paymentTaxRateDao.updateTaxRate(existingTaxRate);

        return mapToResponse(
                paymentTaxRateDao.getTaxRateById(taxRateId));
    }

    // Delete tax rate
    @Override
    public void deleteTaxRate(Long taxRateId) {

        validateTaxRateId(taxRateId);

        PaymentTaxRate existingTaxRate =
                paymentTaxRateDao.getTaxRateById(taxRateId);

        if (existingTaxRate == null) {
            throw new IllegalStateException(
                    "Tax rate not found with ID: " + taxRateId);
        }

        paymentTaxRateDao.deleteTaxRate(taxRateId);
    }

    // Enable or disable tax rate
    @Override
    public PaymentTaxRateResponse updateTaxRateStatus(
            Long taxRateId,
            Boolean status) {

        validateTaxRateId(taxRateId);

        if (status == null) {
            throw new IllegalArgumentException(
                    "Tax rate status is required.");
        }

        PaymentTaxRate existingTaxRate =
                paymentTaxRateDao.getTaxRateById(taxRateId);

        if (existingTaxRate == null) {
            throw new IllegalStateException(
                    "Tax rate not found with ID: " + taxRateId);
        }

        paymentTaxRateDao.updateTaxRateStatus(taxRateId, status);

        return mapToResponse(
                paymentTaxRateDao.getTaxRateById(taxRateId));
    }

    // Validate tax rate request
    private void validateRequest(PaymentTaxRateRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Tax rate request cannot be empty.");
        }

        if (request.getTaxName() == null
                || request.getTaxName().isBlank()) {

            throw new IllegalArgumentException(
                    "Tax name is required.");
        }

        if (request.getRegion() == null
                || request.getRegion().isBlank()) {

            throw new IllegalArgumentException(
                    "Tax region is required.");
        }

        if (request.getTaxRate() == null) {
            throw new IllegalArgumentException(
                    "Tax rate is required.");
        }

        if (request.getTaxRate().compareTo(BigDecimal.ZERO) < 0
                || request.getTaxRate().compareTo(
                        new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "Tax rate must be between 0 and 100.");
        }

        if (request.getTaxType() == null
                || request.getTaxType().isBlank()) {

            throw new IllegalArgumentException(
                    "Tax type is required.");
        }

        String taxType = request.getTaxType().toUpperCase();

        if (!taxType.equals("INCLUSIVE")
                && !taxType.equals("EXCLUSIVE")) {

            throw new IllegalArgumentException(
                    "Tax type must be INCLUSIVE or EXCLUSIVE.");
        }
    }

    // Validate tax rate ID
    private void validateTaxRateId(Long taxRateId) {

        if (taxRateId == null || taxRateId <= 0) {
            throw new IllegalArgumentException(
                    "Valid tax rate ID is required.");
        }
    }

    // Map entity to response DTO
    private PaymentTaxRateResponse mapToResponse(
            PaymentTaxRate taxRate) {

        if (taxRate == null) {
            return null;
        }

        PaymentTaxRateResponse response =
                new PaymentTaxRateResponse();

        response.setTaxRateId(taxRate.getTaxRateId());
        response.setTaxName(taxRate.getTaxName());
        response.setRegion(taxRate.getRegion());
        response.setTaxRate(taxRate.getTaxRate());
        response.setTaxType(taxRate.getTaxType());
        response.setStatus(taxRate.getStatus());
        response.setCreatedAt(taxRate.getCreatedAt());
        response.setUpdatedAt(taxRate.getUpdatedAt());

        return response;
    }
}