package com.example.baristajob.dto.response;

public record ErrorResponse(
        int status,
        String message,
        String timestamp
) {
}
