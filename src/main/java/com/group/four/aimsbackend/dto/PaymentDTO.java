package com.group.four.aimsbackend.dto;

import com.group.four.aimsbackend.entity.PaymentMethod;
import com.group.four.aimsbackend.entity.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {
    private Long id;
    private Long orderId;
    private String transactionId;
    private PaymentMethod paymentMethod;
    private BigDecimal amount;
    private PaymentStatus status;
    private String paymentProvider;
    private String transactionContent;
    private String transactionDate;
}

