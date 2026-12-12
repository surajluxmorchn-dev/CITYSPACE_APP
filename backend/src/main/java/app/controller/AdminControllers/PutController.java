package app.controller.AdminControllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.PutRequestDto;
import app.dto.PutRequestResponseDto;
import app.service.PutRequestService;

@RestController
@RequestMapping("/api/admin/request")
public class PutController {

    private final PutRequestService putRequestService;

    public PutController(PutRequestService putRequestService) {
        this.putRequestService = putRequestService;
    }

    @PutMapping("/update")
    public ResponseEntity<PutRequestResponseDto> updateRequestStatus(
            @RequestBody PutRequestDto requestDto) {

        PutRequestResponseDto response =
                putRequestService.updateRequestStatus(
                        requestDto.getRequestId());

        return ResponseEntity.ok(response);
    }
}
