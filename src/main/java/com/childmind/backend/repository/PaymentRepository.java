package com.childmind.backend.repository;

import com.childmind.backend.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findBySessionId(UUID sessionId);
    Optional<Payment> findByTransactionId(String transactionId);
}