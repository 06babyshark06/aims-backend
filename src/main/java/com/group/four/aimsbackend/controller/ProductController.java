package com.group.four.aimsbackend.controller;

import com.group.four.aimsbackend.dto.*;
import com.group.four.aimsbackend.entity.ProductHistory;
import com.group.four.aimsbackend.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCT_MANAGER')")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> createProduct(
            @Valid @RequestBody ProductDTO productDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        ProductResponseDTO product = productService.createProduct(productDTO, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Product created successfully", product));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> getProduct(@PathVariable Long id) {
        ProductResponseDTO product = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success(product));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ProductResponseDTO>>> searchProducts(
            @ModelAttribute ProductSearchDTO searchDTO) {
        Page<ProductResponseDTO> products = productService.searchProducts(searchDTO);
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    @GetMapping("/random")
    public ResponseEntity<ApiResponse<List<ProductResponseDTO>>> getRandomProducts(
            @RequestParam(defaultValue = "20") int count) {
        List<ProductResponseDTO> products = productService.getRandomProducts(count);
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCT_MANAGER')")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO productDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        ProductResponseDTO product = productService.updateProduct(id, productDTO, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", product));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCT_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        productService.deleteProduct(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully", null));
    }

    @DeleteMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCT_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteProducts(
            @RequestBody List<Long> ids,
            @AuthenticationPrincipal UserDetails userDetails) {
        productService.deleteProducts(ids, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Products deleted successfully", null));
    }

    @PostMapping("/adjust-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCT_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> adjustStock(
            @Valid @RequestBody StockAdjustmentDTO adjustmentDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        productService.adjustStock(adjustmentDTO, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Stock adjusted successfully", null));
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRODUCT_MANAGER')")
    public ResponseEntity<ApiResponse<List<ProductHistory>>> getProductHistory(@PathVariable Long id) {
        List<ProductHistory> history = productService.getProductHistory(id);
        return ResponseEntity.ok(ApiResponse.success(history));
    }
}
