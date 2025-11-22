package com.group.four.aimsbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VietQRCallbackDTO {
    private String transactionId;
    private String accountNo;
    private BigDecimal amount;
    private String content;
    private String transactionDate;
    private String status;
}
