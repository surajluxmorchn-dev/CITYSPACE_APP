package app.dao;

import java.math.BigDecimal;
import java.util.List;

import app.dto.BookingCartItem;
import app.dto.DirectBookingProduct;
import app.entity.Booking;

public interface BookingDao {

    List<BookingCartItem> getCartItemsForBooking(String userId);

    void createBooking(
            String bookingId,
            String userId,
            BigDecimal totalAmount);

    void createBookingItem(
            String bookingItemId,
            String bookingId,
            String productId,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal totalPrice,
            String userId);

    void clearCart(String userId);
    
    void updateBookingStatus(String bookingId, String status);
    
    DirectBookingProduct getProductForBooking(String productId);

    Booking getStoreBookingById(String bookingId);

    int createVendorOrdersForBooking(String bookingId);

    void saveDeliveryDetails(
            String bookingId,
            String recipientName,
            String phoneNumber,
            String address,
            String city,
            String state,
            String pincode,
            String userId);
	
	Booking getBookingById(String bookingId);

    boolean applyPromoCode(
            String bookingId,
            String promoCode,
            BigDecimal discountAmount);
}