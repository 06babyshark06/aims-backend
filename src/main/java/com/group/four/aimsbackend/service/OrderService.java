package com.group.four.aimsbackend.service;

import com.group.four.aimsbackend.dto.*;
import com.group.four.aimsbackend.entity.*;
import com.group.four.aimsbackend.exception.*;
import com.group.four.aimsbackend.repository.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ShippingService shippingService;
    private final ProductRepository productRepository;
    private final EmailService emailService;
    private final ModelMapper modelMapper;

    private static final BigDecimal VAT_RATE = BigDecimal.valueOf(0.10);

    public InvoiceDTO calculateInvoice(String sessionId, String username, DeliveryInfoDTO deliveryInfo) {
        // Get cart
        CartDTO cart = cartService.getOrCreateCart(sessionId, username);

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        // Calculate subtotal (without VAT)
        BigDecimal subtotal = cart.getSubtotal();

        // Calculate VAT
        BigDecimal vatAmount = subtotal.multiply(VAT_RATE);

        // Calculate total with VAT
        BigDecimal totalWithVAT = subtotal.add(vatAmount);

        // Calculate shipping fee
        BigDecimal shippingFee = shippingService.calculateShippingFee(
                cart.getTotalWeight(),
                deliveryInfo.getShippingCity(),
                subtotal
        );

        // Calculate total amount
        BigDecimal totalAmount = totalWithVAT.add(shippingFee);

        // Create invoice
        InvoiceDTO invoice = new InvoiceDTO();
        invoice.setItems(cart.getItems());
        invoice.setSubtotal(subtotal);
        invoice.setVatAmount(vatAmount);
        invoice.setTotalWithVAT(totalWithVAT);
        invoice.setShippingFee(shippingFee);
        invoice.setTotalAmount(totalAmount);
        invoice.setDeliveryInfo(deliveryInfo);

        return invoice;
    }

    @Transactional
    public OrderDTO placeOrder(String sessionId, String username, PlaceOrderRequestDTO request) {
        // Get cart
        CartDTO cart = cartService.validateStock(sessionId, username);

        // Check if all items are available
        boolean hasShortage = cart.getItems().stream()
                .anyMatch(item -> !item.isAvailable() || item.getShortage() > 0);

        if (hasShortage) {
            throw new InsufficientStockException("Some items in cart are out of stock");
        }

        // Calculate invoice
        InvoiceDTO invoice = calculateInvoice(sessionId, username, request.getDeliveryInfo());

        // Create order
        Order order = new Order();
        order.setCustomerName(request.getDeliveryInfo().getCustomerName());
        order.setCustomerEmail(request.getDeliveryInfo().getCustomerEmail());
        order.setCustomerPhone(request.getDeliveryInfo().getCustomerPhone());
        order.setShippingAddress(request.getDeliveryInfo().getShippingAddress());
        order.setShippingCity(request.getDeliveryInfo().getShippingCity());

        order.setSubtotal(invoice.getSubtotal());
        order.setVatAmount(invoice.getVatAmount());
        order.setTotalWithVAT(invoice.getTotalWithVAT());
        order.setShippingFee(invoice.getShippingFee());
        order.setTotalAmount(invoice.getTotalAmount());
        order.setTotalWeight(cart.getTotalWeight());

        order.setPaymentMethod(request.getPaymentMethod());
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);

        // Add order items
        for (CartItemDTO cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();

            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", cartItem.getProductId()));

            orderItem.setProduct(product);
            orderItem.setProductTitle(product.getTitle());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getPrice());
            orderItem.calculateSubtotal();

            order.addItem(orderItem);
        }

        Order savedOrder = orderRepository.save(order);

        return mapToOrderDTO(savedOrder);
    }

    @Transactional
    public void confirmOrder(Long orderId, String transactionId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OrderProcessingException("Order is not in pending state");
        }

        // Mark payment as completed
        order.markAsPaid(transactionId);
        order.setConfirmedAt(LocalDateTime.now());

        orderRepository.save(order);

        // Send confirmation email
        emailService.sendOrderConfirmationEmail(order);
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OrderProcessingException("Only pending orders can be cancelled");
        }

        order.cancel();
        order.markAsRefunded();

        orderRepository.save(order);

        // Send cancellation email
        emailService.sendOrderCancellationEmail(order);
    }

    @Transactional
    public void approveOrder(Long orderId, String approvedBy) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.canBeProcessed()) {
            throw new OrderProcessingException("Order cannot be processed. Status: " + order.getStatus());
        }

        // Check stock again
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            if (product.getQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.getTitle() +
                                ". Available: " + product.getQuantity() +
                                ", Required: " + item.getQuantity()
                );
            }
        }

        // Update product quantities
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.updateQuantity(item.getQuantity());
            productRepository.save(product);
        }

        // Approve order
        order.approve(approvedBy);
        orderRepository.save(order);

        // Send approval email
        emailService.sendOrderApprovedEmail(order);
    }

    @Transactional
    public void rejectOrder(Long orderId, String rejectedBy, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OrderProcessingException("Only pending orders can be rejected");
        }

        order.reject(rejectedBy, reason);
        order.markAsRefunded();

        orderRepository.save(order);

        // Send rejection email
        emailService.sendOrderRejectedEmail(order);
    }

    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
        return mapToOrderDTO(order);
    }

    public Page<OrderDTO> getPendingOrders(Pageable pageable) {
        Page<Order> orders = orderRepository.findByStatus(OrderStatus.PENDING, pageable);
        return orders.map(this::mapToOrderDTO);
    }

    public Page<OrderDTO> getOrdersByCustomerEmail(String email, Pageable pageable) {
        Page<Order> orders = orderRepository.findByCustomerEmail(email, pageable);
        return orders.map(this::mapToOrderDTO);
    }

    private OrderDTO mapToOrderDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setCustomerName(order.getCustomerName());
        dto.setCustomerEmail(order.getCustomerEmail());
        dto.setCustomerPhone(order.getCustomerPhone());
        dto.setShippingAddress(order.getShippingAddress());
        dto.setShippingCity(order.getShippingCity());

        List<OrderItemDTO> itemDTOs = order.getItems().stream()
                .map(this::mapToOrderItemDTO)
                .collect(Collectors.toList());
        dto.setItems(itemDTOs);

        dto.setSubtotal(order.getSubtotal());
        dto.setVatAmount(order.getVatAmount());
        dto.setTotalWithVAT(order.getTotalWithVAT());
        dto.setShippingFee(order.getShippingFee());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setTotalWeight(order.getTotalWeight());

        dto.setStatus(order.getStatus());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setTransactionId(order.getTransactionId());

        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        dto.setCreatedAt(order.getCreatedAt().format(formatter));
        if (order.getConfirmedAt() != null) {
            dto.setConfirmedAt(order.getConfirmedAt().format(formatter));
        }
        if (order.getRejectedAt() != null) {
            dto.setRejectedAt(order.getRejectedAt().format(formatter));
        }
        dto.setRejectionReason(order.getRejectionReason());

        return dto;
    }

    private OrderItemDTO mapToOrderItemDTO(OrderItem item) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(item.getId());
        dto.setProductId(item.getProduct().getId());
        dto.setProductTitle(item.getProductTitle());
        dto.setQuantity(item.getQuantity());
        dto.setPrice(item.getPrice());
        dto.setSubtotal(item.getSubtotal());
        return dto;
    }
}
