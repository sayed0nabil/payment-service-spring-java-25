package edu.sayed.payment_service.service;

import edu.sayed.payment_service.dto.PaymentRequest;
import edu.sayed.payment_service.dto.PaymentResponse;
import edu.sayed.payment_service.exception.NotFoundException;
import edu.sayed.payment_service.model.Payment;
import edu.sayed.payment_service.model.PaymentStatus;
import edu.sayed.payment_service.repository.PaymentRepository;
import edu.sayed.payment_service.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class PaymentServiceImplTest {

    private PaymentRepository repository;
    private PaymentServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(PaymentRepository.class);
        service = new PaymentServiceImpl(repository);
    }

    @Test
    void createShouldSaveAndReturnResponse() {
        PaymentRequest req = new PaymentRequest("Phone", 1, BigDecimal.valueOf(199.99), PaymentStatus.CREATED);
        Payment saved = new Payment(UUID.randomUUID(), "Phone", 1, BigDecimal.valueOf(199.99), PaymentStatus.CREATED);
        when(repository.save(any(Payment.class))).thenReturn(saved);

        PaymentResponse resp = service.create(req);

        assertThat(resp).isNotNull();
        assertThat(resp.productName()).isEqualTo("Phone");
        verify(repository, times(1)).save(any(Payment.class));
    }

    @Test
    void getByIdShouldReturn() {
        UUID id = UUID.randomUUID();
        Payment o = new Payment(id, "X", 1, BigDecimal.ONE, PaymentStatus.CREATED);
        when(repository.findById(id)).thenReturn(Optional.of(o));

        PaymentResponse resp = service.getById(id);
        assertThat(resp.id()).isEqualTo(id);
    }

    @Test
    void getByIdShouldThrowWhenMissing() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getById(id));
    }

    @Test
    void updateShouldModifyExisting() {
        UUID id = UUID.randomUUID();
        Payment existing = new Payment(id, "Old", 1, BigDecimal.ONE, PaymentStatus.CREATED);
        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));

        PaymentRequest req = new PaymentRequest("New", 2, BigDecimal.valueOf(2.5), PaymentStatus.PROCESSING);
        PaymentResponse resp = service.update(id, req);

        assertThat(resp.productName()).isEqualTo("New");
        assertThat(resp.quantity()).isEqualTo(2);
        verify(repository).save(existing);
    }

    @Test
    void deleteShouldRemoveOrThrow() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(new Payment(id, "", 0, null, null)));
        service.delete(id);
        verify(repository).deleteById(id);

        UUID missing = UUID.randomUUID();
        when(repository.findById(missing)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.delete(missing));
    }

    @Test
    void getAllShouldReturnList() {
        when(repository.findAll()).thenReturn(List.of(
                new Payment(UUID.randomUUID(), "A", 1, BigDecimal.ONE, PaymentStatus.CREATED),
                new Payment(UUID.randomUUID(), "B", 2, BigDecimal.TEN, PaymentStatus.CREATED)
        ));

        List<PaymentResponse> list = service.getAll();
        assertThat(list).hasSize(2);
    }
}
