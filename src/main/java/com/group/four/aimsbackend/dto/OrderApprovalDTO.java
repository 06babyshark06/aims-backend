package com.group.four.aimsbackend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderApprovalDTO {
    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotNull(message = "Approval status is required")
    private Boolean approved;

    private String rejectionReason;
}
