package com.group.four.aimsbackend.controller;

import com.group.four.aimsbackend.dto.*;
import com.group.four.aimsbackend.service.CartService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<ApiResponse<CartDTO>> getCart(
            HttpSession session,
            @AuthenticationPrincipal UserDetails userDetails) {
        String sessionId = getOrCreateSessionId(session);
        String username = userDetails != null ? userDetails.getUsername() : null;

        CartDTO cart = cartService.getOrCreateCart(sessionId, username);
        return ResponseEntity.ok(ApiResponse.success(cart));
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartDTO>> addToCart(
            @Valid @RequestBody AddToCartDTO addToCartDTO,
            HttpSession session,
            @AuthenticationPrincipal UserDetails userDetails) {
        String sessionId = getOrCreateSessionId(session);
        String username = userDetails != null ? userDetails.getUsername() : null;

        CartDTO cart = cartService.addToCart(sessionId, username, addToCartDTO);
        return ResponseEntity.ok(ApiResponse.success("Item added to cart", cart));
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<ApiResponse<CartDTO>> updateCartItem(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemDTO updateDTO,
            HttpSession session,
            @AuthenticationPrincipal UserDetails userDetails) {
        String sessionId = getOrCreateSessionId(session);
        String username = userDetails != null ? userDetails.getUsername() : null;

        updateDTO.setProductId(productId);
        CartDTO cart = cartService.updateCartItem(sessionId, username, updateDTO);
        return ResponseEntity.ok(ApiResponse.success("Cart item updated", cart));
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<ApiResponse<CartDTO>> removeFromCart(
            @PathVariable Long productId,
            HttpSession session,
            @AuthenticationPrincipal UserDetails userDetails) {
        String sessionId = getOrCreateSessionId(session);
        String username = userDetails != null ? userDetails.getUsername() : null;

        CartDTO cart = cartService.removeFromCart(sessionId, username, productId);
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart", cart));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart(
            HttpSession session,
            @AuthenticationPrincipal UserDetails userDetails) {
        String sessionId = getOrCreateSessionId(session);
        String username = userDetails != null ? userDetails.getUsername() : null;

        cartService.clearCart(sessionId, username);
        return ResponseEntity.ok(ApiResponse.success("Cart cleared", null));
    }

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<CartDTO>> validateCart(
            HttpSession session,
            @AuthenticationPrincipal UserDetails userDetails) {
        String sessionId = getOrCreateSessionId(session);
        String username = userDetails != null ? userDetails.getUsername() : null;

        CartDTO cart = cartService.validateStock(sessionId, username);
        return ResponseEntity.ok(ApiResponse.success(cart));
    }

    private String getOrCreateSessionId(HttpSession session) {
        String sessionId = (String) session.getAttribute("cartSessionId");
        if (sessionId == null) {
            sessionId = cartService.generateSessionId();
            session.setAttribute("cartSessionId", sessionId);
        }
        return sessionId;
    }
}
