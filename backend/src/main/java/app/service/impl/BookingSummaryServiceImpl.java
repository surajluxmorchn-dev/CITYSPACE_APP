package app.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.stereotype.Service;

import app.dao.BookingDao;
import app.dao.EventDao;
import app.dao.EventTicketTypeDao;
import app.dto.BookingSummaryResponseDto;
import app.entity.Booking;
import app.entity.Event;
import app.entity.EventTicketType;
import app.service.BookingSummaryService;

@Service
public class BookingSummaryServiceImpl implements BookingSummaryService {

    private static final BigDecimal GST_RATE =
            new BigDecimal("9.00");

    private static final BigDecimal PLATFORM_FEE =
            BigDecimal.ZERO;

    private final BookingDao bookingDao;
    private final EventDao eventDao;
    private final EventTicketTypeDao ticketTypeDao;

    public BookingSummaryServiceImpl(
            BookingDao bookingDao,
            EventDao eventDao,
            EventTicketTypeDao ticketTypeDao) {

        this.bookingDao = bookingDao;
        this.eventDao = eventDao;
        this.ticketTypeDao = ticketTypeDao;
    }

    @Override
    public BookingSummaryResponseDto getBookingSummary(
            String bookingId) {

        // GET BOOKING DETAILS

        Booking booking =
                bookingDao.getBookingById(bookingId);

        // GET EVENT DETAILS

        Event event =
                eventDao.getEventById(booking.getId());

        // GET TICKET DETAILS

        EventTicketType ticketType =
                ticketTypeDao.getTicketTypeById(
                        booking.getTicketCategoryId());

        // CALCULATE SUBTOTAL

        BigDecimal subtotal = ticketType.getTicketPrice()
                .multiply(BigDecimal.valueOf(
                        booking.getNumberOfGuests()))
                .setScale(2, RoundingMode.HALF_UP);

        // GET DISCOUNT AMOUNT

        BigDecimal discountAmount =
                booking.getDiscountAmount() == null
                        ? BigDecimal.ZERO
                        : booking.getDiscountAmount();

        // CALCULATE DISCOUNTED SUBTOTAL

        BigDecimal discountedSubtotal =
                subtotal.subtract(discountAmount);

        // CALCULATE GST

        BigDecimal gstAmount = discountedSubtotal
                .multiply(GST_RATE)
                .divide(
                        new BigDecimal("100"),
                        2,
                        RoundingMode.HALF_UP);

        // CALCULATE TOTAL AMOUNT

        BigDecimal totalAmount = discountedSubtotal
                .add(gstAmount)
                .add(PLATFORM_FEE)
                .setScale(2, RoundingMode.HALF_UP);

        // PREPARE RESPONSE

        BookingSummaryResponseDto response =
                new BookingSummaryResponseDto();

        response.setBookingId(
                booking.getBookingId());

        response.setEventName(
                event.getEventName());

        response.setEventDate(
                event.getEventDate() == null
                        ? null
                        : LocalDate.parse(event.getEventDate()));

        response.setStartTime(
                event.getEventTime() == null
                        ? null
                        : LocalTime.parse(event.getEventTime()));

        response.setLocation(
                event.getEventLocation());

        response.setTicketName(
                ticketType.getTicketName());

        response.setTicketQuantity(
                booking.getNumberOfGuests());

        response.setTicketSubtotal(subtotal);

        response.setGstPercentage(GST_RATE);

        response.setGstAmount(gstAmount);

        response.setPlatformFee(PLATFORM_FEE);

        response.setDiscountAmount(discountAmount);

        response.setPromoCode(
                booking.getPromoCode());

        response.setTotalAmount(totalAmount);

        response.setPaymentMethod(
                booking.getPaymentMethod());

        response.setBookingStatus(
                booking.getBookingStatus());

        return response;
    }
}