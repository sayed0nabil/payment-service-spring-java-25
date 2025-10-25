package edu.sayed.payment_service.dto;

import edu.sayed.payment_service.model.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(name = "PaymentResponse", description = "Payment details returned by the API")
public record PaymentResponse(
        @Schema(description = "Unique payment identifier", example = "79ad4165-b561-40b9-b5d6-7d6bb5de10b0") UUID id,
        @Schema(description = "Product name", example = "Widget") String productName,
        @Schema(description = "Quantity of items", example = "2") int quantity,
        @Schema(description = "Unit amount", example = "19.99", format = "decimal") BigDecimal amount,
        @Schema(description = "Payment status", example = "CREATED") PaymentStatus status
) {}
