package com.commerce.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long productId;
    private int quantity;
    private double totalPrice;
    private String destinationCity;
    private String assignedWarehouse;
    private int estimatedDeliveryDays;
    private String status;
    private LocalDateTime createdAt;

    public CustomerOrder() {}

    public CustomerOrder(Long userId, Long productId, int quantity, double totalPrice,
                         String destinationCity, String assignedWarehouse, int estimatedDeliveryDays, String status) {
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.destinationCity = destinationCity;
        this.assignedWarehouse = assignedWarehouse;
        this.estimatedDeliveryDays = estimatedDeliveryDays;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public String getDestinationCity() { return destinationCity; }
    public String getAssignedWarehouse() { return assignedWarehouse; }
    public int getEstimatedDeliveryDays() { return estimatedDeliveryDays; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
