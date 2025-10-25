package edu.sayed.payment_service.service.impl;

import edu.sayed.payment_service.dto.PaymentRequest;
import edu.sayed.payment_service.dto.PaymentResponse;
import edu.sayed.payment_service.exception.NotFoundException;
import edu.sayed.payment_service.model.Payment;
import edu.sayed.payment_service.repository.PaymentRepository;
import edu.sayed.payment_service.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository repository;

    public PaymentServiceImpl(PaymentRepository repository) {
        this.repository = repository;
    }

    @Override
    public PaymentResponse create(PaymentRequest request) {
        Payment payment = Payment.builder()
                .productName(request.productName())
                .quantity(request.quantity())
                .amount(request.amount())
                .status(request.status())
                .build();
        Payment saved = repository.save(payment);
        log.info("Created payment with id={}", saved.getId());
        return toResponse(saved);
    }

    @Override
    public PaymentResponse getById(UUID id) {
        Payment payment = repository.findById(id).orElseThrow(() -> new NotFoundException("Payment not found: " + id));
        log.info("Fetched payment id={}", id);
        return toResponse(payment);
    }

    @Override
    public PaymentResponse update(UUID id, PaymentRequest request) {
        Payment existing = repository.findById(id).orElseThrow(() -> new NotFoundException("Payment not found: " + id));
        existing.setProductName(request.productName());
        existing.setQuantity(request.quantity());
        existing.setPrice(request.amount());
        existing.setStatus(request.status());
        Payment saved = repository.save(existing);
        log.info("Updated payment id={}", id);
        return toResponse(saved);
    }

    @Override
    public void delete(UUID id) {
        if (repository.findById(id).isEmpty()) {
            throw new NotFoundException("Payment not found: " + id);
        }
        repository.deleteById(id);
        log.info("Deleted payment id={}", id);
    }

    @Override
    public List<PaymentResponse> getAll() {
        List<PaymentResponse> list = repository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
        log.info("Fetched {} payments", list.size());
        return list;
    }

    private PaymentResponse toResponse(Payment o) {
        return new PaymentResponse(o.getId(), o.getProductName(), o.getQuantity(), o.getPrice(), o.getStatus());
    }
}
