package com.group.four.aimsbackend.repository;

import com.group.four.aimsbackend.entity.Cart;
import com.group.four.aimsbackend.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByCart(Cart cart);
}
