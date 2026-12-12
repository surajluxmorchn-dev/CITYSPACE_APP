
package app.dao.impl;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.dao.EmptyResultDataAccessException;


import app.entity.Booking;
import app.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.BookingDao;
import app.dto.BookingCartItem;
import app.dto.DirectBookingProduct;

@Repository
public class BookingDaoImpl implements BookingDao {

    // ==========================================
    // JDBC TEMPLATE
    // ==========================================

    @Autowired
    private JdbcTemplate jdbcTemplate;


    // ==========================================
    // SQL QUERIES
    // ==========================================

    @Value("${store.getCartItemsForBooking}")
    private String getCartItemsForBookingQuery;

    @Value("${store.createBooking}")
    private String createBookingQuery;

    @Value("${store.createBookingItem}")
    private String createBookingItemQuery;

    @Value("${store.clearCart}")
    private String clearCartQuery;

    @Value("${store.updateBookingStatus}")
    private String updateBookingStatusQuery;

    @Value("${store.getProductForBooking}")
    private String getProductForBookingQuery;
    
    @Value("${GET_BOOKING_BY_ID}")
    private String getBookingByIdQuery;

    @Value("${APPLY_PROMO_CODE}")
    private String applyPromoCodeQuery;


    // ==========================================
    // GET CART ITEMS FOR BOOKING
    // ==========================================

    @Override
    public List<BookingCartItem> getCartItemsForBooking(String userId) {

        return jdbcTemplate.query(
                getCartItemsForBookingQuery,
                (rs, rowNum) -> {

                    BookingCartItem item = new BookingCartItem();

                    item.setProductId(
                            rs.getString("product_id"));

                    item.setQuantity(
                            rs.getInt("quantity"));

                    item.setProductPrice(
                            rs.getBigDecimal("product_price"));

                    return item;
                },
                userId);
    }


    // ==========================================
    // CREATE PARENT BOOKING
    // ==========================================

    @Override
    public void createBooking(
            String bookingId,
            String userId,
            BigDecimal totalAmount) {

        jdbcTemplate.update(
                createBookingQuery,
                bookingId,
                userId,
                totalAmount,
                "CONFIRMED",
                userId);
    }


    // ==========================================
    // CREATE BOOKING ITEM
    // ==========================================

    @Override
    public void createBookingItem(
            String bookingItemId,
            String bookingId,
            String productId,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal totalPrice,
            String userId) {

        jdbcTemplate.update(
                createBookingItemQuery,
                bookingItemId,
                bookingId,
                productId,
                quantity,
                unitPrice,
                totalPrice,
                "CONFIRMED",
                userId);
    }


    // ==========================================
    // CLEAR USER CART
    // ==========================================

    @Override
    public void clearCart(String userId) {

        jdbcTemplate.update(
                clearCartQuery,
                userId);
    }


    // ==========================================
    // UPDATE BOOKING STATUS
    // ==========================================

    @Override
    public void updateBookingStatus(
            String bookingId,
            String status) {

        jdbcTemplate.update(
                updateBookingStatusQuery,
                status,
                bookingId);
    }


    // ==========================================
    // GET PRODUCT FOR DIRECT BOOKING
    // ==========================================

    @Override
    public DirectBookingProduct getProductForBooking(String productId) {

        return jdbcTemplate.queryForObject(
                getProductForBookingQuery,
                (rs, rowNum) -> {

                    DirectBookingProduct product =
                            new DirectBookingProduct();

                    product.setProductId(
                            rs.getString("product_id"));

                    product.setProductName(
                            rs.getString("product_name"));

                    product.setProductPrice(
                            rs.getBigDecimal("product_price"));

                    product.setAvailableQuantity(
                            rs.getInt("available_quantity"));

                    return product;
                },
                productId);
    }
	
	
    @Override
    public Booking getBookingById(String bookingId) {
        return findBooking(getBookingByIdQuery, bookingId);
    }


    private Booking findBooking(String sql, String bookingId) {
        try {
            return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {

                Booking booking = new Booking();

                booking.setBookingId(rs.getString("booking_id"));
                booking.setUserId(rs.getString("user_id"));
                booking.setId(rs.getString("id"));
                booking.setVendorId(rs.getString("vendor_id"));
                booking.setBookingDate(rs.getString("booking_date"));
                booking.setSlotId(rs.getString("slot_id"));

                booking.setNumberOfGuests(
                        rs.getInt("number_of_guests"));

                booking.setBookingStatus(
                        rs.getString("booking_status"));

                booking.setTotalAmount(
                        rs.getBigDecimal("total_amount"));

                booking.setTicketCategoryId(
                        rs.getString("ticket_category_id"));

                booking.setPromoCode(
                        rs.getString("promo_code"));

                return booking;

            }, bookingId);

        } catch (EmptyResultDataAccessException ex) {
            throw new ResourceNotFoundException("Booking not found");
        }
    }
	@Override
	public boolean applyPromoCode(
	        String bookingId,
	        String promoCode,
	        BigDecimal discountAmount) {

	    int rowsAffected = jdbcTemplate.update(
	            applyPromoCodeQuery,
	            promoCode,
	            discountAmount,
	            bookingId
	    );

	    return rowsAffected > 0;
	}

}
