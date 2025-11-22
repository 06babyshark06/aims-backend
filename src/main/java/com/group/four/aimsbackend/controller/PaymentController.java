package com.group.four.aimsbackend.controller;

import com.group.four.aimsbackend.dto.*;
import com.group.four.aimsbackend.entity.PaymentMethod;
import com.group.four.aimsbackend.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<PaymentDTO>> createPayment(
            @Valid @RequestBody PaymentRequestDTO request) {
        PaymentDTO payment = paymentService.createPayment(
                request.getOrderId(),
                request.getPaymentMethod()
        );
        return ResponseEntity.ok(ApiResponse.success("Payment created successfully", payment));
    }

    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<ApiResponse<PaymentDTO>> getPaymentByTransactionId(
            @PathVariable String transactionId) {
        PaymentDTO payment = paymentService.getPaymentByTransactionId(transactionId);
        return ResponseEntity.ok(ApiResponse.success(payment));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PaymentDTO>> getPaymentByOrderId(
            @PathVariable Long orderId) {
        PaymentDTO payment = paymentService.getPaymentByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success(payment));
    }

    // VietQR endpoints (placeholder - needs actual implementation)
    @PostMapping("/vietqr/generate")
    public ResponseEntity<ApiResponse<PaymentResponseDTO>> generateVietQR(
            @Valid @RequestBody PaymentRequestDTO request) {
        // TODO: Implement VietQR generation
        // This requires VietQRService implementation

        PaymentResponseDTO response = new PaymentResponseDTO();
        response.setTransactionId(paymentService.createPayment(request.getOrderId(), PaymentMethod.QR_CODE).getTransactionId());
        response.setPaymentMethod(PaymentMethod.QR_CODE);
        response.setAmount(request.getAmount());
        response.setStatus("PENDING");
        response.setMessage("VietQR generation - To be implemented");

        return ResponseEntity.ok(ApiResponse.success("QR code generated", response));
    }

    @PostMapping("/vietqr/callback")
    public ResponseEntity<ApiResponse<Void>> handleVietQRCallback(
            @RequestBody VietQRCallbackDTO callback) {
        // TODO: Implement VietQR callback handling
        // Verify callback signature
        // Update payment status

        paymentService.processPayment(
                callback.getTransactionId(),
                callback.getTransactionId(),
                "VietQR"
        );

        return ResponseEntity.ok(ApiResponse.success("Callback processed", null));
    }

    // PayPal endpoints (placeholder - needs actual implementation)
    @PostMapping("/paypal/create")
    public ResponseEntity<ApiResponse<PaymentResponseDTO>> createPayPalOrder(
            @Valid @RequestBody PaymentRequestDTO request) {
        // TODO: Implement PayPal order creation
        // This requires PayPalService implementation

        PaymentResponseDTO response = new PaymentResponseDTO();
        response.setTransactionId(paymentService.createPayment(request.getOrderId(), PaymentMethod.PAYPAL).getTransactionId());
        response.setPaymentMethod(PaymentMethod.PAYPAL);
        response.setAmount(request.getAmount());
        response.setStatus("PENDING");
        response.setMessage("PayPal order creation - To be implemented");

        return ResponseEntity.ok(ApiResponse.success("PayPal order created", response));
    }

    @PostMapping("/paypal/execute")
    public ResponseEntity<ApiResponse<Void>> executePayPalPayment(
            @RequestParam String paymentId,
            @RequestParam String payerId) {
        // TODO: Implement PayPal payment execution

        return ResponseEntity.ok(ApiResponse.success("Payment executed", null));
    }

    @PostMapping("/refund")
    public ResponseEntity<ApiResponse<Void>> refundPayment(
            @RequestParam String transactionId,
            @RequestParam String refundTransactionId) {
        paymentService.refundPayment(transactionId, refundTransactionId);
        return ResponseEntity.ok(ApiResponse.success("Payment refunded successfully", null));
    }
}
