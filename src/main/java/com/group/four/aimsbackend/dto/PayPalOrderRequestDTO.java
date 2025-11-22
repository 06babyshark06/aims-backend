package com.group.four.aimsbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayPalOrderRequestDTO {
    private BigDecimal amount;
    private String currency = "USD";
    private String description;
    private String returnUrl;
    private String cancelUrl;
}
