package com.food.delivery_service.enums;

public enum DeliveryStatus {
    PENDING, // En attente d'attribution
    ASSIGNED, // Livreur assigne
    PICKED_UP, // Commande recuperee
    IN_TRANSIT, // En route
    DELIVERED // Livree
}
