package com.group.four.aimsbackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "product_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private ActionType actionType;

    @Column(name = "performed_by", nullable = false)
    private String performedBy;

    @Column(name = "action_date", nullable = false)
    private LocalDateTime actionDate;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "stock_change")
    private Integer stockChange;

    @Column(name = "stock_change_reason")
    private String stockChangeReason;

    @PrePersist
    protected void onCreate() {
        actionDate = LocalDateTime.now();
    }

    public enum ActionType {
        ADDED,
        UPDATED,
        DELETED,
        DEACTIVATED,
        ACTIVATED,
        STOCK_ADJUSTED,
        PRICE_CHANGED
    }

    public static ProductHistory createAddHistory(Product product, String performedBy) {
        ProductHistory history = new ProductHistory();
        history.setProduct(product);
        history.setActionType(ActionType.ADDED);
        history.setPerformedBy(performedBy);
        history.setDescription("Product added to system");
        history.setNewValue(product.toString());
        return history;
    }

    public static ProductHistory createUpdateHistory(Product product, String performedBy, String oldValue, String newValue) {
        ProductHistory history = new ProductHistory();
        history.setProduct(product);
        history.setActionType(ActionType.UPDATED);
        history.setPerformedBy(performedBy);
        history.setDescription("Product information updated");
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        return history;
    }

    public static ProductHistory createDeleteHistory(Product product, String performedBy) {
        ProductHistory history = new ProductHistory();
        history.setProduct(product);
        history.setActionType(ActionType.DELETED);
        history.setPerformedBy(performedBy);
        history.setDescription("Product deleted from system");
        history.setOldValue(product.toString());
        return history;
    }

    public static ProductHistory createStockAdjustmentHistory(Product product, String performedBy, Integer stockChange, String reason) {
        ProductHistory history = new ProductHistory();
        history.setProduct(product);
        history.setActionType(ActionType.STOCK_ADJUSTED);
        history.setPerformedBy(performedBy);
        history.setStockChange(stockChange);
        history.setStockChangeReason(reason);
        history.setDescription("Stock quantity adjusted: " + stockChange + " units. Reason: " + reason);
        return history;
    }
}
