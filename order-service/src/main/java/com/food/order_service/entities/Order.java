package com.food.order_service.entities;

import com.food.order_service.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId; // Reference vers auth-service
    private Long restaurantId; // Reference vers restaurant-service
    private String restaurantName; // Copie du nom (denormalisation)

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;

    private double totalPrice;
    private LocalDateTime orderTime;
    private LocalDateTime estimatedDeliveryTime;
    private String deliveryAddress;
    private String notes; // Instructions speciales

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        orderTime = LocalDateTime.now();
        if (status == null) {
            status = OrderStatus.PENDING;
        }
    }

    // Ajouter un item a la commande
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        recalculateTotal();
    }

    // Supprimer un item de la commande
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
        recalculateTotal();
    }

    // Recalculer le total
    public void recalculateTotal() {
        this.totalPrice = items.stream()
                .mapToDouble(OrderItem::getSubtotal)
                .sum();
    }
}
