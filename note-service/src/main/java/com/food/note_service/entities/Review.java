package com.food.note_service.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId; // Auteur de l'avis
    private String userName; // Nom de l'auteur

    private Long restaurantId; // Restaurant note (nullable si avis sur commande)
    private String restaurantName; // Nom du restaurant

    private Long orderId; // Commande notee (nullable si avis sur restaurant)

    @Column(nullable = false)
    private int rating; // Note de 1 a 5

    @Column(length = 1000)
    private String comment; // Commentaire

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
