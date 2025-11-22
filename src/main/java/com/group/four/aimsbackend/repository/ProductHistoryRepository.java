package com.group.four.aimsbackend.repository;

import com.group.four.aimsbackend.entity.Product;
import com.group.four.aimsbackend.entity.ProductHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductHistoryRepository extends JpaRepository<ProductHistory, Long> {
    List<ProductHistory> findByProduct(Product product);
    List<ProductHistory> findByProductOrderByActionDateDesc(Product product);
    List<ProductHistory> findByPerformedBy(String performedBy);
}
