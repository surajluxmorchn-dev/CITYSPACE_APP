
package app.service.impl;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import app.dao.PutRequestDao;
import app.dto.PutRequestResponseDto;
import app.service.PutRequestService;

@Service
public class PutRequestServiceimpl implements PutRequestService {

    private final PutRequestDao putRequestDao;

    public PutRequestServiceimpl(PutRequestDao putRequestDao) {
        this.putRequestDao = putRequestDao;
    }

    @Override
    public PutRequestResponseDto updateRequestStatus(String requestId) {

        if (requestId == null || requestId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request ID is required");
        }

        String normalizedRequestId = requestId.trim();

        String status = "COMPLETE";

        LocalDateTime updatedAt = LocalDateTime.now();

        String updatedBy = "SYSTEM";

        int rowsUpdated = putRequestDao.updateRequestStatus(
                normalizedRequestId,
                status,
                updatedAt,
                updatedBy
        );

        if (rowsUpdated == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Request not found: " + normalizedRequestId);
        }

        return new PutRequestResponseDto(
                "Request status updated successfully",
                normalizedRequestId,
                status
        );
    }
}
