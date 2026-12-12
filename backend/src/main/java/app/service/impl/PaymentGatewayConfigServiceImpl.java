package app.service.impl;

import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import app.dao.PaymentGatewayConfigDao;
import app.dto.PaymentGatewayConfigRequest;
import app.dto.PaymentGatewayConfigResponse;
import app.entity.PaymentGatewayConfig;
import app.service.PaymentGatewayConfigService;
import app.util.EncryptionUtil;

@Service
public class PaymentGatewayConfigServiceImpl
        implements PaymentGatewayConfigService {

    private static final String RAZORPAY_TEST_URL =
            "https://api.razorpay.com/v1/payments?count=1";

    @Autowired
    private PaymentGatewayConfigDao paymentGatewayConfigDao;

    @Autowired
    private EncryptionUtil encryptionUtil;

    // GET CONFIGURATION
    @Override
    public PaymentGatewayConfigResponse getGatewayConfiguration() {

        PaymentGatewayConfig config =
                paymentGatewayConfigDao.getGatewayConfiguration();

        if (config == null) {
            return null;
        }

        return mapToResponse(config);
    }

    // CREATE CONFIGURATION
    @Override
    public PaymentGatewayConfigResponse createGatewayConfiguration(
            PaymentGatewayConfigRequest request) {

        validateRequest(request, true);

        PaymentGatewayConfig existing =
                paymentGatewayConfigDao.getGatewayConfiguration();

        if (existing != null) {
            throw new IllegalStateException(
                    "Payment gateway configuration already exists.");
        }

        PaymentGatewayConfig config = new PaymentGatewayConfig();

        config.setRazorpayKeyId(request.getRazorpayKeyId());

        config.setRazorpayKeySecret(
                encryptionUtil.encrypt(request.getRazorpayKeySecret()));

        // Encrypt webhook secret only when provided.
        if (request.getWebhookSecret() != null
                && !request.getWebhookSecret().isBlank()) {

            config.setWebhookSecret(
                    encryptionUtil.encrypt(request.getWebhookSecret()));
        }

        config.setWebhookUrl(request.getWebhookUrl());

        config.setEnvironment(
                request.getEnvironment().toUpperCase(Locale.ROOT));

        // Gateway must remain disabled until connection testing succeeds.
        config.setGatewayEnabled(false);

        config.setConnectionStatus("DISCONNECTED");

        config.setCreatedAt(LocalDateTime.now());
        config.setUpdatedAt(LocalDateTime.now());

        paymentGatewayConfigDao.insertGatewayConfiguration(config);

        PaymentGatewayConfig savedConfig =
                paymentGatewayConfigDao.getGatewayConfiguration();

        return mapToResponse(savedConfig);
    }

    // UPDATE CONFIGURATION
    @Override
    public PaymentGatewayConfigResponse updateGatewayConfiguration(
            PaymentGatewayConfigRequest request) {

        validateRequest(request, false);

        PaymentGatewayConfig existing =
                paymentGatewayConfigDao.getGatewayConfiguration();

        if (existing == null) {
            throw new IllegalStateException(
                    "Payment gateway configuration not found.");
        }

        boolean keyIdChanged =
                !existing.getRazorpayKeyId()
                        .equals(request.getRazorpayKeyId());

        boolean environmentChanged =
                existing.getEnvironment() == null
                || !existing.getEnvironment().equalsIgnoreCase(
                        request.getEnvironment());

        boolean newSecretProvided =
                request.getRazorpayKeySecret() != null
                && !request.getRazorpayKeySecret().isBlank();

        // New secret is mandatory when Key ID or environment changes.
        if ((keyIdChanged || environmentChanged)
                && !newSecretProvided) {

            throw new IllegalArgumentException(
                    "New Razorpay Key Secret is required when changing Key ID or environment.");
        }

        boolean credentialsChanged =
                keyIdChanged || environmentChanged || newSecretProvided;

        existing.setRazorpayKeyId(request.getRazorpayKeyId());

        // Replace Key Secret only when a new value is provided.
        if (newSecretProvided) {

            existing.setRazorpayKeySecret(
                    encryptionUtil.encrypt(request.getRazorpayKeySecret()));
        }

        // Replace Webhook Secret only when a new value is provided.
        if (request.getWebhookSecret() != null
                && !request.getWebhookSecret().isBlank()) {

            existing.setWebhookSecret(
                    encryptionUtil.encrypt(request.getWebhookSecret()));
        }

        existing.setWebhookUrl(request.getWebhookUrl());

        existing.setEnvironment(
                request.getEnvironment().toUpperCase(Locale.ROOT));

        if (credentialsChanged) {

            // Credentials changed. Connection must be tested again.
            existing.setConnectionStatus("DISCONNECTED");

            // Disable gateway until successful connection testing.
            existing.setGatewayEnabled(false);

        } else if (request.getGatewayEnabled() != null) {

            if (request.getGatewayEnabled()
                    && !"CONNECTED".equalsIgnoreCase(
                            existing.getConnectionStatus())) {

                throw new IllegalStateException(
                        "Test the Razorpay connection successfully before enabling the gateway.");
            }

            existing.setGatewayEnabled(request.getGatewayEnabled());
        }

        existing.setUpdatedAt(LocalDateTime.now());

        paymentGatewayConfigDao.updateGatewayConfiguration(existing);

        PaymentGatewayConfig updatedConfig =
                paymentGatewayConfigDao.getGatewayConfiguration();

        return mapToResponse(updatedConfig);
    }

    // ENABLE / DISABLE GATEWAY
    @Override
    public PaymentGatewayConfigResponse updateGatewayStatus(
            Boolean gatewayEnabled) {

        if (gatewayEnabled == null) {
            throw new IllegalArgumentException(
                    "Gateway status is required.");
        }

        PaymentGatewayConfig config =
                paymentGatewayConfigDao.getGatewayConfiguration();

        if (config == null) {
            throw new IllegalStateException(
                    "Payment gateway configuration not found.");
        }

        if (gatewayEnabled
                && !"CONNECTED".equalsIgnoreCase(
                        config.getConnectionStatus())) {

            throw new IllegalStateException(
                    "Test the Razorpay connection successfully before enabling the gateway.");
        }

        paymentGatewayConfigDao.updateGatewayStatus(
                config.getConfigId(), gatewayEnabled);

        return mapToResponse(
                paymentGatewayConfigDao.getGatewayConfiguration());
    }

    // TEST RAZORPAY CONNECTION
    @Override
    public PaymentGatewayConfigResponse testGatewayConnection() {

        PaymentGatewayConfig config =
                paymentGatewayConfigDao.getGatewayConfiguration();

        if (config == null) {
            throw new IllegalStateException(
                    "Payment gateway configuration not found.");
        }

        try {

            String decryptedSecret =
                    encryptionUtil.decrypt(config.getRazorpayKeySecret());

            // Configure connection and read timeouts.
            SimpleClientHttpRequestFactory requestFactory =
                    new SimpleClientHttpRequestFactory();

            requestFactory.setConnectTimeout(5000);
            requestFactory.setReadTimeout(10000);

            RestTemplate restTemplate =
                    new RestTemplate(requestFactory);

            HttpHeaders headers = new HttpHeaders();

            headers.setBasicAuth(
                    config.getRazorpayKeyId(),
                    decryptedSecret);

            HttpEntity<String> entity =
                    new HttpEntity<>(headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            RAZORPAY_TEST_URL,
                            HttpMethod.GET,
                            entity,
                            String.class);

            if (response.getStatusCode().is2xxSuccessful()) {

                paymentGatewayConfigDao.updateConnectionStatus(
                        config.getConfigId(), "CONNECTED");

            } else {

                paymentGatewayConfigDao.updateConnectionStatus(
                        config.getConfigId(), "DISCONNECTED");
            }

        } catch (RestClientException ex) {

            paymentGatewayConfigDao.updateConnectionStatus(
                    config.getConfigId(), "DISCONNECTED");

            throw new IllegalStateException(
                    "Razorpay connection failed. Please verify your credentials and network connection.",
                    ex);

        } catch (RuntimeException ex) {

            paymentGatewayConfigDao.updateConnectionStatus(
                    config.getConfigId(), "DISCONNECTED");

            throw new IllegalStateException(
                    "Unable to test Razorpay connection. Please verify the stored credentials and encryption configuration.",
                    ex);
        }

        return mapToResponse(
                paymentGatewayConfigDao.getGatewayConfiguration());
    }

    // REQUEST VALIDATION
    private void validateRequest(
            PaymentGatewayConfigRequest request,
            boolean requireSecret) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Payment gateway request is required.");
        }

        if (request.getRazorpayKeyId() == null
                || request.getRazorpayKeyId().isBlank()) {

            throw new IllegalArgumentException(
                    "Razorpay Key ID is required.");
        }

        if (requireSecret
                && (request.getRazorpayKeySecret() == null
                || request.getRazorpayKeySecret().isBlank())) {

            throw new IllegalArgumentException(
                    "Razorpay Key Secret is required.");
        }

        if (request.getEnvironment() == null
                || request.getEnvironment().isBlank()) {

            throw new IllegalArgumentException(
                    "Environment is required.");
        }

        String environment =
                request.getEnvironment().toUpperCase(Locale.ROOT);

        if (!environment.equals("TEST")
                && !environment.equals("LIVE")) {

            throw new IllegalArgumentException(
                    "Environment must be TEST or LIVE.");
        }

        if (environment.equals("TEST")
                && !request.getRazorpayKeyId().startsWith("rzp_test_")) {

            throw new IllegalArgumentException(
                    "Invalid Razorpay Test Key ID.");
        }

        if (environment.equals("LIVE")
                && !request.getRazorpayKeyId().startsWith("rzp_live_")) {

            throw new IllegalArgumentException(
                    "Invalid Razorpay Live Key ID.");
        }

        if (request.getWebhookUrl() != null
                && !request.getWebhookUrl().isBlank()
                && !request.getWebhookUrl().startsWith("https://")) {

            throw new IllegalArgumentException(
                    "Webhook URL must use HTTPS.");
        }
    }

    // RESPONSE MAPPER
    private PaymentGatewayConfigResponse mapToResponse(
            PaymentGatewayConfig config) {

        if (config == null) {
            return null;
        }

        PaymentGatewayConfigResponse response =
                new PaymentGatewayConfigResponse();

        response.setConfigId(config.getConfigId());
        response.setRazorpayKeyId(config.getRazorpayKeyId());
        response.setWebhookUrl(config.getWebhookUrl());
        response.setEnvironment(config.getEnvironment());
        response.setGatewayEnabled(config.getGatewayEnabled());
        response.setConnectionStatus(config.getConnectionStatus());
        response.setCreatedAt(config.getCreatedAt());
        response.setUpdatedAt(config.getUpdatedAt());

        // Never expose Key Secret or Webhook Secret.

        return response;
    }
}