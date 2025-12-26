package com.food.delivery_service.entities;

import com.food.delivery_service.enums.DeliveryStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Delivery {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId; // Reference vers order-service
    private Long driverId; // Reference vers auth-service (livreur)
    private String driverName; // Nom du livreur

    @Enumerated(EnumType.STRING)
    private DeliveryStatus status = DeliveryStatus.PENDING;

    private String currentLocation;
    private String pickupAddress; // Adresse du restaurant
    private String deliveryAddress; // Adresse de livraison

    private LocalDateTime createdTime;
    private LocalDateTime assignedTime;
    private LocalDateTime pickedUpTime;
    private LocalDateTime deliveredTime;
    private LocalDateTime estimatedDeliveryTime;

    @PrePersist
    protected void onCreate() {
        createdTime = LocalDateTime.now();
        if (status == null) {
            status = DeliveryStatus.PENDING;
        }
    }
}
