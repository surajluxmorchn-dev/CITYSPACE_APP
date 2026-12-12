package app.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseDto<T> {

    private Boolean success;
    private Integer status;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    // SUCCESS WITH CUSTOM STATUS
    public static <T> ApiResponseDto<T> success(
            Integer status,
            String message,
            T data) {

        return new ApiResponseDto<>(
                true,
                status,
                message,
                data,
                LocalDateTime.now()
        );
    }

    // SUCCESS WITH DEFAULT STATUS
    public static <T> ApiResponseDto<T> success(
            String message,
            T data) {

        return success(200, message, data);
    }

    // FAILURE WITH CUSTOM STATUS AND DATA
    public static <T> ApiResponseDto<T> failure(
            Integer status,
            String message,
            T data) {

        return new ApiResponseDto<>(
                false,
                status,
                message,
                data,
                LocalDateTime.now()
        );
    }

    // FAILURE WITH CUSTOM STATUS
    public static <T> ApiResponseDto<T> failure(
            Integer status,
            String message) {

        return failure(status, message, null);
    }

    // FAILURE WITH DEFAULT STATUS
    public static <T> ApiResponseDto<T> failure(
            String message) {

        return failure(400, message, null);
    }

    // ERROR WITH CUSTOM STATUS
    public static <T> ApiResponseDto<T> error(
            Integer status,
            String message) {

        return failure(status, message, null);
    }

    // ERROR WITH CUSTOM STATUS AND DATA
    public static <T> ApiResponseDto<T> error(
            Integer status,
            String message,
            T data) {

        return failure(status, message, data);
    }
}