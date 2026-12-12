package app.dto;

public record VendorRegistrationDto<T>(
        String registrationType,
        String vendorId,
        String vendorName,
        T registration) {
}
