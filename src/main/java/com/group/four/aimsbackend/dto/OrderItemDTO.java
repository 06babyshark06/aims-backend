package com.group.four.aimsbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDTO {
    private Long id;
    private Long productId;
    private String productTitle;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal subtotal;
}
