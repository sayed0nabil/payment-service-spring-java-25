package edu.sayed.payment_service.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(name = "ErrorResponse", description = "Standard error response")
public record ErrorResponse(
        @Schema(description = "Timestamp when the error occurred", example = "2025-10-24T12:00:00Z") Instant timestamp,
        @Schema(description = "HTTP status code", example = "400") int status,
        @Schema(description = "Short error", example = "Bad Request") String error,
        @Schema(description = "Detailed error message", example = "productName must not be blank") String message,
        @Schema(description = "Request path", example = "/api/payments") String path
) {}
