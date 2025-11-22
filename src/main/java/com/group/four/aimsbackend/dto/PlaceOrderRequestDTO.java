package com.group.four.aimsbackend.dto;

import com.group.four.aimsbackend.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlaceOrderRequestDTO {
    @NotNull(message = "Delivery information is required")
    private DeliveryInfoDTO deliveryInfo;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;
}
