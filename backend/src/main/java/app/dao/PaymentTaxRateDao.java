package app.dao;

import java.util.List;

import app.entity.PaymentTaxRate;

public interface PaymentTaxRateDao {

    // Fetch all tax rates
    List<PaymentTaxRate> getAllTaxRates();

    // Fetch tax rate by ID
    PaymentTaxRate getTaxRateById(Long taxRateId);

    // Insert a new tax rate
    int insertTaxRate(PaymentTaxRate taxRate);

    // Update existing tax rate
    int updateTaxRate(PaymentTaxRate taxRate);

    // Delete tax rate
    int deleteTaxRate(Long taxRateId);

    // Enable or disable tax rate
    int updateTaxRateStatus(Long taxRateId, Boolean status);
}