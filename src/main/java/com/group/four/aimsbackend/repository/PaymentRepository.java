package com.group.four.aimsbackend.repository;

import com.group.four.aimsbackend.entity.Order;
import com.group.four.aimsbackend.entity.Payment;
import com.group.four.aimsbackend.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByTransactionId(String transactionId);
    Optional<Payment> findByOrder(Order order);
    List<Payment> findByStatus(PaymentStatus status);
}
