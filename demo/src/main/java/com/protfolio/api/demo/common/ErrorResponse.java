package com.protfolio.api.demo.common;

import java.time.LocalDateTime;

public record ErrorResponse(
    LocalDateTime timestamp,
    String requestId,
    int status,
    String error,
    String message,
    String path
) {
    
}
