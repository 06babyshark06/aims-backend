package com.group.four.aimsbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDTO {
    private Long id;
    private Long productId;
    private String productTitle;
    private String productType;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal subtotal;
    private Integer availableStock;
    private Integer shortage;
    private boolean available;
}
