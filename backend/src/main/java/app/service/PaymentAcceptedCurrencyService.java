package app.service;

import java.util.List;

import app.dto.PaymentAcceptedCurrencyRequest;
import app.dto.PaymentAcceptedCurrencyResponse;

public interface PaymentAcceptedCurrencyService {

    List<PaymentAcceptedCurrencyResponse> getAllAcceptedCurrencies();

    PaymentAcceptedCurrencyResponse getAcceptedCurrencyById(Long currencyId);

    PaymentAcceptedCurrencyResponse createAcceptedCurrency(
            PaymentAcceptedCurrencyRequest request);

    PaymentAcceptedCurrencyResponse updateAcceptedCurrency(
            Long currencyId,
            PaymentAcceptedCurrencyRequest request);

    void deleteAcceptedCurrency(Long currencyId);

    void updateAcceptedCurrencyStatus(Long currencyId, Boolean status);
}