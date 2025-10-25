package edu.sayed.payment_service.controller;

import edu.sayed.payment_service.dto.PaymentRequest;
import edu.sayed.payment_service.dto.PaymentResponse;
import edu.sayed.payment_service.exception.ErrorResponse;
import edu.sayed.payment_service.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "payments", description = "Payment API")
public class PaymentController {

    @Value("${INSTANCE_ID}")
    private String instanceId;

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @Operation(summary = "Create payment", description = "Create a new payment and return the created resource with Location header")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Payment created",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Payment payload",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = PaymentRequest.class),
                    examples = {@io.swagger.v3.oas.annotations.media.ExampleObject(value = "{\"productName\":\"Widget\",\"quantity\":2,\"amount\":19.99,\"status\":\"CREATED\"}")}
            )
    )
    public ResponseEntity<PaymentResponse> create(@Valid @org.springframework.web.bind.annotation.RequestBody PaymentRequest request, UriComponentsBuilder ucb) {
        PaymentResponse response = paymentService.create(request);
        URI location = ucb.path("/api/payments/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment by id", description = "Retrieve a single payment by its UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentResponse.class))),
            @ApiResponse(responseCode = "404", description = "Payment not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PaymentResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all payments", description = "Retrieve all payments")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of payments",
                    content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = PaymentResponse.class))))
    })
    public ResponseEntity<List<PaymentResponse>> getAll() {
        return ResponseEntity.ok(paymentService.getAll());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update payment", description = "Update an existing payment by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment updated",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = PaymentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Payment not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Updated payment payload",
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = PaymentRequest.class),
                    examples = {@io.swagger.v3.oas.annotations.media.ExampleObject(value = "{\"productName\":\"Widget Pro\",\"quantity\":3,\"amount\":29.95,\"status\":\"PROCESSING\"}")}
            )
    )
    public ResponseEntity<PaymentResponse> update(@PathVariable UUID id, @Valid @org.springframework.web.bind.annotation.RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete payment", description = "Delete an payment by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Payment deleted"),
            @ApiResponse(responseCode = "404", description = "Payment not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        paymentService.delete(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/instance")
    public ResponseEntity<?> getInstance() {
        return ResponseEntity.ok("Instance Id: " + instanceId);
    }
}
