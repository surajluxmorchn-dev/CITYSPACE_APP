package app.service;

import app.dto.VendorEmailDto;
import app.dto.EmailResponseDto;

public interface VendorEmailService {

    EmailResponseDto sendBlockEmail(
            VendorEmailDto dto);

    EmailResponseDto sendUnblockEmail(
            VendorEmailDto dto);
}