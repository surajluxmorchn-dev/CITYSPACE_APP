package app.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailResponseDto {

    private boolean success;

    private String message;

    private String vendorId;

    private String recipient;
}