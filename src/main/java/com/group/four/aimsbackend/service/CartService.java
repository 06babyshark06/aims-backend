package com.group.four.aimsbackend.service;

import com.group.four.aimsbackend.dto.AddToCartDTO;
import com.group.four.aimsbackend.dto.CartDTO;
import com.group.four.aimsbackend.dto.CartItemDTO;
import com.group.four.aimsbackend.dto.UpdateCartItemDTO;
import com.group.four.aimsbackend.entity.Cart;
import com.group.four.aimsbackend.entity.CartItem;
import com.group.four.aimsbackend.entity.Product;
import com.group.four.aimsbackend.entity.User;
import com.group.four.aimsbackend.exception.InsufficientStockException;
import com.group.four.aimsbackend.exception.ResourceNotFoundException;
import com.group.four.aimsbackend.repository.CartItemRepository;
import com.group.four.aimsbackend.repository.CartRepository;
import com.group.four.aimsbackend.repository.ProductRepository;
import com.group.four.aimsbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public CartDTO getOrCreateCart(String sessionId, String username) {
        Cart cart;

        if (username != null) {
            // Logged-in user
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
            cart = cartRepository.findByUser(user)
                    .orElseGet(() -> createCartForUser(user));
        } else {
            // Guest user
            cart = cartRepository.findBySessionId(sessionId)
                    .orElseGet(() -> createCartForGuest(sessionId));
        }

        return mapToCartDTO(cart);
    }

    private Cart createCartForUser(User user) {
        Cart cart = new Cart();
        cart.setUser(user);
        return cartRepository.save(cart);
    }

    private Cart createCartForGuest(String sessionId) {
        Cart cart = new Cart();
        cart.setSessionId(sessionId);
        return cartRepository.save(cart);
    }

    @Transactional
    public CartDTO addToCart(String sessionId, String username, AddToCartDTO addToCartDTO) {
        Cart cart = getCartEntity(sessionId, username);
        Product product = productRepository.findById(addToCartDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", addToCartDTO.getProductId()));

        // Check stock availability
        if (product.getQuantity() < addToCartDTO.getQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock for product: " + product.getTitle() +
                            ". Available: " + product.getQuantity() +
                            ", Requested: " + addToCartDTO.getQuantity()
            );
        }

        cart.addItem(product, addToCartDTO.getQuantity());
        cartRepository.save(cart);

        return mapToCartDTO(cart);
    }

    @Transactional
    public CartDTO updateCartItem(String sessionId, String username, UpdateCartItemDTO updateDTO) {
        Cart cart = getCartEntity(sessionId, username);
        cart.updateItemQuantity(updateDTO.getProductId(), updateDTO.getQuantity());
        cartRepository.save(cart);

        return mapToCartDTO(cart);
    }

    @Transactional
    public CartDTO removeFromCart(String sessionId, String username, Long productId) {
        Cart cart = getCartEntity(sessionId, username);
        cart.removeItem(productId);
        cartRepository.save(cart);

        return mapToCartDTO(cart);
    }

    @Transactional
    public void clearCart(String sessionId, String username) {
        Cart cart = getCartEntity(sessionId, username);
        cart.clear();
        cartRepository.save(cart);
    }

    public CartDTO validateStock(String sessionId, String username) {
        Cart cart = getCartEntity(sessionId, username);
        CartDTO cartDTO = mapToCartDTO(cart);

        // Check each item for stock availability
        boolean hasShortage = false;
        for (CartItemDTO itemDTO : cartDTO.getItems()) {
            if (!itemDTO.isAvailable() || itemDTO.getShortage() > 0) {
                hasShortage = true;
            }
        }

        return cartDTO;
    }

    private Cart getCartEntity(String sessionId, String username) {
        if (username != null) {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
            return cartRepository.findByUser(user)
                    .orElseGet(() -> createCartForUser(user));
        } else {
            return cartRepository.findBySessionId(sessionId)
                    .orElseGet(() -> createCartForGuest(sessionId));
        }
    }

    private CartDTO mapToCartDTO(Cart cart) {
        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());

        List<CartItemDTO> itemDTOs = cart.getItems().stream()
                .map(this::mapToCartItemDTO)
                .collect(Collectors.toList());

        dto.setItems(itemDTOs);
        dto.setSubtotal(cart.getTotalPrice());
        dto.setTotalWithVAT(cart.getTotalPriceWithVAT());
        dto.setTotalWeight(cart.getTotalWeight());
        dto.setTotalItems(cart.getItems().size());

        return dto;
    }

    private CartItemDTO mapToCartItemDTO(CartItem item) {
        CartItemDTO dto = new CartItemDTO();
        dto.setId(item.getId());
        dto.setProductId(item.getProduct().getId());
        dto.setProductTitle(item.getProduct().getTitle());
        dto.setProductType(item.getProduct().getClass().getSimpleName().toLowerCase());
        dto.setQuantity(item.getQuantity());
        dto.setPrice(item.getPrice());
        dto.setSubtotal(item.getSubtotal());
        dto.setAvailableStock(item.getProduct().getQuantity());
        dto.setShortage(item.getShortage());
        dto.setAvailable(item.isAvailable());

        return dto;
    }

    public String generateSessionId() {
        return UUID.randomUUID().toString();
    }
}
