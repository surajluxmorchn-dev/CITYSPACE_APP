package app.dao;

import java.util.List;

import app.entity.PaymentAcceptedCurrency;

public interface PaymentAcceptedCurrencyDao {

    List<PaymentAcceptedCurrency> getAllAcceptedCurrencies();

    PaymentAcceptedCurrency getAcceptedCurrencyById(Long currencyId);

    PaymentAcceptedCurrency getAcceptedCurrencyByCode(String currencyCode);

    int insertAcceptedCurrency(PaymentAcceptedCurrency currency);

    int updateAcceptedCurrency(PaymentAcceptedCurrency currency);

    int deleteAcceptedCurrency(Long currencyId);

    int updateAcceptedCurrencyStatus(Long currencyId, Boolean status);
}