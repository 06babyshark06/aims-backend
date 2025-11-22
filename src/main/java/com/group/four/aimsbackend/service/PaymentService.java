package com.group.four.aimsbackend.service;

import com.group.four.aimsbackend.dto.*;
import com.group.four.aimsbackend.entity.*;
import com.group.four.aimsbackend.exception.PaymentException;
import com.group.four.aimsbackend.exception.ResourceNotFoundException;
import com.group.four.aimsbackend.repository.OrderRepository;
import com.group.four.aimsbackend.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public PaymentDTO createPayment(Long orderId, PaymentMethod paymentMethod) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // Check if payment already exists
        if (paymentRepository.findByOrder(order).isPresent()) {
            throw new PaymentException("Payment already exists for this order");
        }

        // Create payment record
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(paymentMethod);
        payment.setAmount(order.getTotalAmount());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setTransactionId(generateTransactionId());
        payment.setTransactionDate(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        return mapToPaymentDTO(savedPayment);
    }

    @Transactional
    public void processPayment(String transactionId, String providerTransactionId, String provider) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "transactionId", transactionId));

        payment.setPaymentProvider(provider);
        payment.setProviderTransactionId(providerTransactionId);
        payment.markAsCompleted();

        paymentRepository.save(payment);

        // Update order
        Order order = payment.getOrder();
        order.markAsPaid(transactionId);
        orderRepository.save(order);

        log.info("Payment processed successfully: {}", transactionId);
    }

    @Transactional
    public void refundPayment(String transactionId, String refundTransactionId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "transactionId", transactionId));

        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new PaymentException("Only completed payments can be refunded");
        }

        payment.refund(refundTransactionId, payment.getAmount());
        paymentRepository.save(payment);

        // Update order
        Order order = payment.getOrder();
        order.markAsRefunded();
        orderRepository.save(order);

        log.info("Payment refunded successfully: {}", transactionId);
    }

    public PaymentDTO getPaymentByTransactionId(String transactionId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "transactionId", transactionId));
        return mapToPaymentDTO(payment);
    }

    public PaymentDTO getPaymentByOrderId(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        Payment payment = paymentRepository.findByOrder(order)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order", "orderId", orderId));

        return mapToPaymentDTO(payment);
    }

    private String generateTransactionId() {
        return "TXN-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 10000);
    }

    private PaymentDTO mapToPaymentDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId());
        dto.setOrderId(payment.getOrder().getId());
        dto.setTransactionId(payment.getTransactionId());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setAmount(payment.getAmount());
        dto.setStatus(payment.getStatus());
        dto.setPaymentProvider(payment.getPaymentProvider());
        dto.setTransactionContent(payment.getTransactionContent());
        dto.setTransactionDate(payment.getTransactionDate().toString());
        return dto;
    }
}
