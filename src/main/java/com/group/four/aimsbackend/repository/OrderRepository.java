package com.group.four.aimsbackend.repository;

import com.group.four.aimsbackend.entity.Order;
import com.group.four.aimsbackend.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNumber(String orderNumber);
    List<Order> findByStatus(OrderStatus status);
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    List<Order> findByCustomerEmail(String customerEmail);
    Page<Order> findByCustomerEmail(String customerEmail, Pageable pageable);
}
