
package app.service;

import app.dto.BookingSummaryResponseDto;

public interface BookingSummaryService {

    BookingSummaryResponseDto getBookingSummary(String bookingId);

}

