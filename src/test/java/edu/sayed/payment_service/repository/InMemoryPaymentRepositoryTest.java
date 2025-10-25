package edu.sayed.payment_service.repository;

import edu.sayed.payment_service.model.Payment;
import edu.sayed.payment_service.model.PaymentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryPaymentRepositoryTest {

    private InMemoryPaymentRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPaymentRepository();
    }

    @Test
    void saveAndFindById() {
        Payment payment = new Payment(null, "Book", 2, BigDecimal.valueOf(9.99), PaymentStatus.CREATED);

        Payment saved = repository.save(payment);
        Optional<Payment> fetched = repository.findById(saved.getId());

        assertThat(fetched).isPresent();
        assertThat(fetched.get().getProductName()).isEqualTo("Book");
    }

    @Test
    void findAllAndDelete() {
        Payment o1 = repository.save(new Payment(null, "A", 1, BigDecimal.ONE, PaymentStatus.CREATED));
        Payment o2 = repository.save(new Payment(null, "B", 2, BigDecimal.TEN, PaymentStatus.CREATED));

        List<Payment> list = repository.findAll();
        assertThat(list).hasSize(2);

        repository.deleteById(o1.getId());
        assertThat(repository.findAll()).hasSize(1);
    }
}
