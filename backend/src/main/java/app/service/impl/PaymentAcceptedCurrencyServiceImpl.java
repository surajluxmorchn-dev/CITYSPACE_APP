package app.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dao.PaymentAcceptedCurrencyDao;
import app.dao.PaymentCurrencySettingsDao;
import app.dto.PaymentAcceptedCurrencyRequest;
import app.dto.PaymentAcceptedCurrencyResponse;
import app.entity.PaymentAcceptedCurrency;
import app.entity.PaymentCurrencySettings;
import app.service.PaymentAcceptedCurrencyService;

@Service
public class PaymentAcceptedCurrencyServiceImpl implements PaymentAcceptedCurrencyService {

    @Autowired
    private PaymentAcceptedCurrencyDao paymentAcceptedCurrencyDao;

    @Autowired
    private PaymentCurrencySettingsDao paymentCurrencySettingsDao;

    @Override
    public List<PaymentAcceptedCurrencyResponse> getAllAcceptedCurrencies() {

        List<PaymentAcceptedCurrency> currencies =
                paymentAcceptedCurrencyDao.getAllAcceptedCurrencies();

        return currencies.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentAcceptedCurrencyResponse getAcceptedCurrencyById(Long currencyId) {

        validateCurrencyId(currencyId);

        PaymentAcceptedCurrency currency =
                paymentAcceptedCurrencyDao.getAcceptedCurrencyById(currencyId);

        if (currency == null) {
            throw new IllegalArgumentException("Accepted currency not found");
        }

        return mapToResponse(currency);
    }

    @Override
    public PaymentAcceptedCurrencyResponse createAcceptedCurrency(
            PaymentAcceptedCurrencyRequest request) {

        validateRequest(request);

        String primaryCurrency = getPrimaryCurrency();

        if (primaryCurrency.equals(request.getCurrencyCode())) {
            throw new IllegalArgumentException(
                    "Primary settlement currency cannot be added as an accepted currency");
        }

        PaymentAcceptedCurrency existingCurrency =
                paymentAcceptedCurrencyDao.getAcceptedCurrencyByCode(
                        request.getCurrencyCode());

        if (existingCurrency != null) {
            throw new IllegalArgumentException(
                    "Currency code already exists: " + request.getCurrencyCode());
        }

        PaymentAcceptedCurrency currency = new PaymentAcceptedCurrency();

        currency.setCurrencyCode(request.getCurrencyCode());
        currency.setCurrencyName(request.getCurrencyName());
        currency.setCurrencySymbol(request.getCurrencySymbol());
        currency.setExchangeRate(request.getExchangeRate());
        currency.setStatus(request.getStatus());

        LocalDateTime now = LocalDateTime.now();

        currency.setCreatedAt(now);
        currency.setUpdatedAt(now);

        int result = paymentAcceptedCurrencyDao.insertAcceptedCurrency(currency);

        if (result <= 0 || currency.getCurrencyId() == null) {
            throw new IllegalStateException("Failed to create accepted currency");
        }

        PaymentAcceptedCurrency savedCurrency =
                paymentAcceptedCurrencyDao.getAcceptedCurrencyById(
                        currency.getCurrencyId());

        if (savedCurrency == null) {
            throw new IllegalStateException(
                    "Currency was created but could not be retrieved");
        }

        return mapToResponse(savedCurrency);
    }

    @Override
    public PaymentAcceptedCurrencyResponse updateAcceptedCurrency(
            Long currencyId,
            PaymentAcceptedCurrencyRequest request) {

        validateCurrencyId(currencyId);
        validateRequest(request);

        PaymentAcceptedCurrency existingCurrency =
                paymentAcceptedCurrencyDao.getAcceptedCurrencyById(currencyId);

        if (existingCurrency == null) {
            throw new IllegalArgumentException("Accepted currency not found");
        }

        String primaryCurrency = getPrimaryCurrency();

        if (primaryCurrency.equals(request.getCurrencyCode())) {
            throw new IllegalArgumentException(
                    "Primary settlement currency cannot be added as an accepted currency");
        }

        PaymentAcceptedCurrency duplicateCurrency =
                paymentAcceptedCurrencyDao.getAcceptedCurrencyByCode(
                        request.getCurrencyCode());

        if (duplicateCurrency != null
                && !duplicateCurrency.getCurrencyId().equals(currencyId)) {

            throw new IllegalArgumentException(
                    "Currency code already exists: " + request.getCurrencyCode());
        }

        existingCurrency.setCurrencyCode(request.getCurrencyCode());
        existingCurrency.setCurrencyName(request.getCurrencyName());
        existingCurrency.setCurrencySymbol(request.getCurrencySymbol());
        existingCurrency.setExchangeRate(request.getExchangeRate());
        existingCurrency.setStatus(request.getStatus());
        existingCurrency.setUpdatedAt(LocalDateTime.now());

        int result =
                paymentAcceptedCurrencyDao.updateAcceptedCurrency(existingCurrency);

        if (result <= 0) {
            throw new IllegalStateException("Failed to update accepted currency");
        }

        PaymentAcceptedCurrency updatedCurrency =
                paymentAcceptedCurrencyDao.getAcceptedCurrencyById(currencyId);

        return mapToResponse(updatedCurrency);
    }

    @Override
    public void deleteAcceptedCurrency(Long currencyId) {

        validateCurrencyId(currencyId);

        PaymentAcceptedCurrency existingCurrency =
                paymentAcceptedCurrencyDao.getAcceptedCurrencyById(currencyId);

        if (existingCurrency == null) {
            throw new IllegalArgumentException("Accepted currency not found");
        }

        String primaryCurrency = getPrimaryCurrency();

        if (primaryCurrency.equals(existingCurrency.getCurrencyCode())) {
            throw new IllegalStateException(
                    "Primary settlement currency cannot be deleted");
        }

        int result = paymentAcceptedCurrencyDao.deleteAcceptedCurrency(currencyId);

        if (result <= 0) {
            throw new IllegalStateException("Failed to delete accepted currency");
        }
    }

    @Override
    public void updateAcceptedCurrencyStatus(Long currencyId, Boolean status) {

        validateCurrencyId(currencyId);

        if (status == null) {
            throw new IllegalArgumentException("Currency status is required");
        }

        PaymentAcceptedCurrency existingCurrency =
                paymentAcceptedCurrencyDao.getAcceptedCurrencyById(currencyId);

        if (existingCurrency == null) {
            throw new IllegalArgumentException("Accepted currency not found");
        }

        String primaryCurrency = getPrimaryCurrency();

        if (primaryCurrency.equals(existingCurrency.getCurrencyCode())
                && !status) {

            throw new IllegalStateException(
                    "Primary settlement currency cannot be disabled");
        }

        int result =
                paymentAcceptedCurrencyDao.updateAcceptedCurrencyStatus(
                        currencyId, status);

        if (result <= 0) {
            throw new IllegalStateException(
                    "Failed to update accepted currency status");
        }
    }

    private String getPrimaryCurrency() {

        PaymentCurrencySettings settings =
                paymentCurrencySettingsDao.getCurrencySettings();

        if (settings == null) {
            throw new IllegalStateException(
                    "Primary currency settings must be configured first");
        }

        return settings.getPrimaryCurrency();
    }

    private void validateCurrencyId(Long currencyId) {

        if (currencyId == null || currencyId <= 0) {
            throw new IllegalArgumentException("Invalid currency ID");
        }
    }

    private void validateRequest(PaymentAcceptedCurrencyRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Accepted currency request cannot be null");
        }

        if (request.getCurrencyCode() == null
                || !request.getCurrencyCode().matches("^[A-Z]{3}$")) {

            throw new IllegalArgumentException(
                    "Currency code must contain exactly three uppercase letters");
        }

        if (request.getCurrencyName() == null
                || request.getCurrencyName().isBlank()) {

            throw new IllegalArgumentException("Currency name is required");
        }

        if (request.getCurrencySymbol() == null
                || request.getCurrencySymbol().isBlank()) {

            throw new IllegalArgumentException("Currency symbol is required");
        }

        if (request.getExchangeRate() == null
                || request.getExchangeRate().signum() <= 0) {

            throw new IllegalArgumentException(
                    "Exchange rate must be greater than zero");
        }

        if (request.getStatus() == null) {
            throw new IllegalArgumentException("Currency status is required");
        }
    }

    private PaymentAcceptedCurrencyResponse mapToResponse(
            PaymentAcceptedCurrency currency) {

        PaymentAcceptedCurrencyResponse response =
                new PaymentAcceptedCurrencyResponse();

        response.setCurrencyId(currency.getCurrencyId());
        response.setCurrencyCode(currency.getCurrencyCode());
        response.setCurrencyName(currency.getCurrencyName());
        response.setCurrencySymbol(currency.getCurrencySymbol());
        response.setExchangeRate(currency.getExchangeRate());
        response.setStatus(currency.getStatus());
        response.setCreatedAt(currency.getCreatedAt());
        response.setUpdatedAt(currency.getUpdatedAt());

        return response;
    }
}