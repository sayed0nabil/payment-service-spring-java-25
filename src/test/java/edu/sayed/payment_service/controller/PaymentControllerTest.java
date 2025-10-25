package edu.sayed.payment_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sayed.payment_service.dto.PaymentRequest;
import edu.sayed.payment_service.dto.PaymentResponse;
import edu.sayed.payment_service.model.PaymentStatus;
import edu.sayed.payment_service.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PaymentControllerTest {

    private MockMvc mockMvc;
    private PaymentService paymentService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        paymentService = Mockito.mock(PaymentService.class);
        PaymentController controller = new PaymentController(paymentService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new edu.sayed.payment_service.exception.GlobalExceptionHandler())
                .build();
    }

    @Test
    void createEndpoint() throws Exception {
        PaymentRequest req = new PaymentRequest("Phone", 1, BigDecimal.valueOf(199.99), PaymentStatus.CREATED);
        PaymentResponse resp = new PaymentResponse(UUID.randomUUID(), "Phone", 1, BigDecimal.valueOf(199.99), PaymentStatus.CREATED);
        Mockito.when(paymentService.create(any(PaymentRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.productName").value("Phone"));
    }

    @Test
    void createLocationHeaderContainsId() throws Exception {
        UUID id = UUID.randomUUID();
        PaymentRequest req = new PaymentRequest("Phone", 1, BigDecimal.valueOf(199.99), PaymentStatus.CREATED);
        PaymentResponse resp = new PaymentResponse(id, "Phone", 1, BigDecimal.valueOf(199.99), PaymentStatus.CREATED);
        Mockito.when(paymentService.create(any(PaymentRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/payments/" + id)));
    }

    @Test
    void createValidationFailure() throws Exception {
        // productName blank and quantity 0 should trigger validation errors
        PaymentRequest req = new PaymentRequest("", 0, BigDecimal.valueOf(10), PaymentStatus.CREATED);

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

        Mockito.verify(paymentService, Mockito.never()).create(any(PaymentRequest.class));
    }

    @Test
    void getByIdEndpoint() throws Exception {
        UUID id = UUID.randomUUID();
        PaymentResponse resp = new PaymentResponse(id, "X", 1, BigDecimal.ONE, PaymentStatus.CREATED);
        Mockito.when(paymentService.getById(id)).thenReturn(resp);

        mockMvc.perform(get("/api/payments/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void getByIdWithMalformedUuidReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/payments/not-a-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllEndpoint() throws Exception {
        PaymentResponse a = new PaymentResponse(UUID.randomUUID(), "A", 1, BigDecimal.ONE, PaymentStatus.CREATED);
        PaymentResponse b = new PaymentResponse(UUID.randomUUID(), "B", 2, BigDecimal.TEN, PaymentStatus.CREATED);
        Mockito.when(paymentService.getAll()).thenReturn(List.of(a, b));

        mockMvc.perform(get("/api/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getAllEndpointEmptyList() throws Exception {
        Mockito.when(paymentService.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void updateEndpoint() throws Exception {
        UUID id = UUID.randomUUID();
        PaymentRequest req = new PaymentRequest("New", 2, BigDecimal.valueOf(2.5), PaymentStatus.PROCESSING);
        PaymentResponse resp = new PaymentResponse(id, "New", 2, BigDecimal.valueOf(2.5), PaymentStatus.PROCESSING);
        Mockito.when(paymentService.update(eq(id), any(PaymentRequest.class))).thenReturn(resp);

        mockMvc.perform(put("/api/payments/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("New"));
    }

    @Test
    void deleteEndpoint() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.doNothing().when(paymentService).delete(id);

        mockMvc.perform(delete("/api/payments/" + id))
                .andExpect(status().isNoContent());
    }
}
