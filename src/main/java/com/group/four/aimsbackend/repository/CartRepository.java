package com.group.four.aimsbackend.repository;

import com.group.four.aimsbackend.entity.Cart;
import com.group.four.aimsbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findBySessionId(String sessionId);
    Optional<Cart> findByUser(User user);
}
