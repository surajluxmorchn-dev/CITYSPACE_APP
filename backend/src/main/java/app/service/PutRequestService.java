
package app.service;

import app.dto.PutRequestResponseDto;

public interface PutRequestService {

    PutRequestResponseDto updateRequestStatus(String requestId);
}
