package com.group.four.aimsbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VietQRRequestDTO {
    @NotBlank(message = "Account number is required")
    private String accountNo;

    @NotBlank(message = "Account name is required")
    private String accountName;

    @NotBlank(message = "Bank code is required")
    private String acqId;

    @NotNull(message = "Amount is required")
    private Long amount;

    @NotBlank(message = "Transaction content is required")
    private String addInfo;

    private String format = "text";
    private String template = "compact";
}
