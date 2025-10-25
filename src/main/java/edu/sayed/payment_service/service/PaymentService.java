package edu.sayed.payment_service.service;

import edu.sayed.payment_service.dto.PaymentRequest;
import edu.sayed.payment_service.dto.PaymentResponse;

import java.util.List;
import java.util.UUID;

public interface PaymentService {
    PaymentResponse create(PaymentRequest request);
    PaymentResponse getById(UUID id);
    PaymentResponse update(UUID id, PaymentRequest request);
    void delete(UUID id);
    List<PaymentResponse> getAll();
}

