package com.food.order_service.enums;

public enum OrderStatus {
    PENDING, // En attente de confirmation
    CONFIRMED, // Confirmee par le restaurant
    PREPARING, // En preparation
    READY, // Prete pour livraison
    IN_DELIVERY, // En cours de livraison
    DELIVERED, // Livree
    CANCELLED // Annulee
}
