package com.group.four.aimsbackend.dto;

import com.group.four.aimsbackend.entity.OrderStatus;
import com.group.four.aimsbackend.entity.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private String orderNumber;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String shippingAddress;
    private String shippingCity;
    private List<OrderItemDTO> items;
    private BigDecimal subtotal;
    private BigDecimal vatAmount;
    private BigDecimal totalWithVAT;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
    private Double totalWeight;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private String transactionId;
    private String createdAt;
    private String confirmedAt;
    private String rejectedAt;
    private String rejectionReason;
}
