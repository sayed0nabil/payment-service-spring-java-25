package edu.sayed.payment_service.dto;

import edu.sayed.payment_service.model.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(name = "PaymentRequest", description = "Request payload to create or update an payment")
public record PaymentRequest(
        @Schema(description = "Product name", example = "Widget", required = true)
        @NotBlank(message = "productName must not be blank") String productName,

        @Schema(description = "Quantity of items", example = "2", required = true)
        @Positive(message = "quantity must be greater than zero") int quantity,

        @Schema(description = "Unit amount", example = "19.99", required = true, format = "decimal")
        @NotNull(message = "amount is required") @DecimalMin(value = "0.0", inclusive = false, message = "amount must be greater than 0") BigDecimal amount,

        @Schema(description = "Payment status", example = "CREATED", required = true)
        @NotNull(message = "status is required") PaymentStatus status
) {}
