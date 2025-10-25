package edu.sayed.payment_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {
    edu.sayed.payment_service.model.Payment save(edu.sayed.payment_service.model.Payment payment);
    Optional<edu.sayed.payment_service.model.Payment> findById(UUID id);
    List<edu.sayed.payment_service.model.Payment> findAll();
    void deleteById(UUID id);
}
