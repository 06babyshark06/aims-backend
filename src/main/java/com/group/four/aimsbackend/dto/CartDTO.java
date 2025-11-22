package com.group.four.aimsbackend.dto;

import com.group.four.aimsbackend.entity.OrderStatus;
import com.group.four.aimsbackend.entity.PaymentMethod;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    private Long id;
    private List<CartItemDTO> items;
    private BigDecimal subtotal;
    private BigDecimal totalWithVAT;
    private Double totalWeight;
    private Integer totalItems;
}

