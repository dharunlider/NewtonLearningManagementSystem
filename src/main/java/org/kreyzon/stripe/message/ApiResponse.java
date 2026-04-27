package org.kreyzon.stripe.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private String message;
    private int status;
    private LocalDateTime timestamp;
    private T data;

    // ✅ message only
    public static <T> ApiResponse<T> of(String message, int status) {
        return ApiResponse.<T>builder()
                .message(message)
                .status(status)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // ✅ message + data
    public static <T> ApiResponse<T> of(String message, int status, T data) {
        return ApiResponse.<T>builder()
                .message(message)
                .status(status)
                .timestamp(LocalDateTime.now())
                .data(data)
                .build();
    }
}