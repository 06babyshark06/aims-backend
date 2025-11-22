package com.group.four.aimsbackend.dto;

import com.group.four.aimsbackend.entity.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseDTO {
    private String transactionId;
    private PaymentMethod paymentMethod;
    private BigDecimal amount;
    private String status;
    private String qrCodeUrl; // For VietQR
    private String paymentUrl; // For PayPal
    private String message;
}
