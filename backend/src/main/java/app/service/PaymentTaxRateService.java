package app.service;

import java.util.List;

import app.dto.PaymentTaxRateRequest;
import app.dto.PaymentTaxRateResponse;

public interface PaymentTaxRateService {

    // Fetch all tax rates
    List<PaymentTaxRateResponse> getAllTaxRates();

    // Fetch tax rate by ID
    PaymentTaxRateResponse getTaxRateById(Long taxRateId);

    // Add a new tax rate
    PaymentTaxRateResponse createTaxRate(
            PaymentTaxRateRequest request);

    // Update existing tax rate
    PaymentTaxRateResponse updateTaxRate(
            Long taxRateId,
            PaymentTaxRateRequest request);

    // Delete tax rate
    void deleteTaxRate(Long taxRateId);

    // Enable or disable tax rate
    PaymentTaxRateResponse updateTaxRateStatus(
            Long taxRateId,
            Boolean status);
}