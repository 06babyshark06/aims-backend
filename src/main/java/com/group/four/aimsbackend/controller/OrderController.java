package com.group.four.aimsbackend.controller;

import com.group.four.aimsbackend.dto.*;
import com.group.four.aimsbackend.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/calculate-shipping")
    public ResponseEntity<ApiResponse<InvoiceDTO>> calculateShipping(
            @Valid @RequestBody DeliveryInfoDTO deliveryInfo,
            HttpSession session,
            @AuthenticationPrincipal UserDetails userDetails) {
        String sessionId = (String) session.getAttribute("cartSessionId");
        String username = userDetails != null ? userDetails.getUsername() : null;

        InvoiceDTO invoice = orderService.calculateInvoice(sessionId, username, deliveryInfo);
        return ResponseEntity.ok(ApiResponse.success(invoice));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderDTO>> placeOrder(
            @Valid @RequestBody PlaceOrderRequestDTO request,
            HttpSession session,
            @AuthenticationPrincipal UserDetails userDetails) {
        String sessionId = (String) session.getAttribute("cartSessionId");
        String username = userDetails != null ? userDetails.getUsername() : null;

        OrderDTO order = orderService.placeOrder(sessionId, username, request);
        return ResponseEntity.ok(ApiResponse.success("Order placed successfully", order));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<Void>> confirmOrder(
            @PathVariable Long id,
            @Valid @RequestBody ConfirmOrderDTO confirmDTO) {
        if (confirmDTO.getConfirmed()) {
            orderService.confirmOrder(id, confirmDTO.getTransactionId());
            return ResponseEntity.ok(ApiResponse.success("Order confirmed successfully", null));
        } else {
            orderService.cancelOrder(id);
            return ResponseEntity.ok(ApiResponse.success("Order cancelled successfully", null));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderDTO>> getOrder(@PathVariable Long id) {
        OrderDTO order = orderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.success(order));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCT_MANAGER')")
    public ResponseEntity<ApiResponse<Page<OrderDTO>>> getPendingOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<OrderDTO> orders = orderService.getPendingOrders(pageable);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCT_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> approveOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        orderService.approveOrder(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Order approved successfully", null));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCT_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> rejectOrder(
            @PathVariable Long id,
            @RequestBody OrderApprovalDTO approvalDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        orderService.rejectOrder(id, userDetails.getUsername(), approvalDTO.getRejectionReason());
        return ResponseEntity.ok(ApiResponse.success("Order rejected successfully", null));
    }

    @GetMapping("/my-orders")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<OrderDTO>>> getMyOrders(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<OrderDTO> orders = orderService.getOrdersByCustomerEmail(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }
}
