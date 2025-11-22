package com.group.four.aimsbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDTO {
    private List<CartItemDTO> items;
    private BigDecimal subtotal;
    private BigDecimal vatAmount;
    private BigDecimal totalWithVAT;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
    private DeliveryInfoDTO deliveryInfo;
}
