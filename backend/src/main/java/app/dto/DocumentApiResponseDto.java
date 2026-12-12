package app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentApiResponseDto<T> {

    private T data;

    public static <T> DocumentApiResponseDto<T> of(T data) {
        return new DocumentApiResponseDto<>(data);
    }
}
