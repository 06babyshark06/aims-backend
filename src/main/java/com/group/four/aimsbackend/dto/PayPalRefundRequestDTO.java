package com.group.four.aimsbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayPalRefundRequestDTO {
    @NotBlank(message = "Capture ID is required")
    private String captureId;

    @NotNull(message = "Amount is required")
    private BigDecimal amount;

    private String note;
}
