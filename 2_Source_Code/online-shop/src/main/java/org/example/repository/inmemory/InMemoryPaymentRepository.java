package org.example.repository.inmemory;

import org.example.model.Payment;
import org.example.repository.PaymentRepository;

/**
 * In-memory {@link PaymentRepository}; data lives as long as the application runs.
 */
public class InMemoryPaymentRepository extends InMemoryRepository<Payment> implements PaymentRepository {

    public InMemoryPaymentRepository() {
        super(Payment::getId);
    }
}
