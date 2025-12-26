package com.food.note_service.controller;

import com.food.note_service.entities.Review;
import com.food.note_service.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * POST /api/reviews - Creer un nouvel avis
     */
    @PostMapping
    public ResponseEntity<Review> createReview(@RequestBody Review review) {
        Review created = reviewService.createReview(review);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * GET /api/reviews - Liste tous les avis
     */
    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    /**
     * GET /api/reviews/{id} - Details d'un avis
     */
    @GetMapping("/{id}")
    public ResponseEntity<Review> getReviewById(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getReviewById(id));
    }

    /**
     * GET /api/reviews/restaurant/{restaurantId} - Avis d'un restaurant
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<Review>> getReviewsByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(reviewService.getReviewsByRestaurant(restaurantId));
    }

    /**
     * GET /api/reviews/restaurant/{restaurantId}/stats - Statistiques d'un
     * restaurant
     */
    @GetMapping("/restaurant/{restaurantId}/stats")
    public ResponseEntity<Map<String, Object>> getRestaurantStats(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(reviewService.getRestaurantRatingStats(restaurantId));
    }

    /**
     * GET /api/reviews/user/{userId} - Avis d'un utilisateur
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getReviewsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(reviewService.getReviewsByUser(userId));
    }

    /**
     * PUT /api/reviews/{id} - Mettre a jour un avis
     */
    @PutMapping("/{id}")
    public ResponseEntity<Review> updateReview(@PathVariable Long id, @RequestBody Review review) {
        return ResponseEntity.ok(reviewService.updateReview(id, review));
    }

    /**
     * DELETE /api/reviews/{id} - Supprimer un avis
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}
