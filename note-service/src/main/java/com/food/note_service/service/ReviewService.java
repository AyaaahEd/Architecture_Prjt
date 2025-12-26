package com.food.note_service.service;

import com.food.note_service.entities.Review;
import com.food.note_service.exception.InvalidReviewException;
import com.food.note_service.exception.ResourceNotFoundException;
import com.food.note_service.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    /**
     * Cree un nouvel avis
     */
    public Review createReview(Review review) {
        validateReview(review);
        return reviewRepository.save(review);
    }

    /**
     * Recupere un avis par son ID
     */
    public Review getReviewById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avis", id));
    }

    /**
     * Recupere tous les avis d'un restaurant
     */
    public List<Review> getReviewsByRestaurant(Long restaurantId) {
        return reviewRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId);
    }

    /**
     * Recupere tous les avis d'un utilisateur
     */
    public List<Review> getReviewsByUser(Long userId) {
        return reviewRepository.findByUserId(userId);
    }

    /**
     * Recupere la note moyenne d'un restaurant
     */
    public Map<String, Object> getRestaurantRatingStats(Long restaurantId) {
        Double avgRating = reviewRepository.getAverageRatingByRestaurantId(restaurantId);
        Long count = reviewRepository.countByRestaurantId(restaurantId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("restaurantId", restaurantId);
        stats.put("averageRating", avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : 0.0);
        stats.put("totalReviews", count);

        return stats;
    }

    /**
     * Met a jour un avis
     */
    public Review updateReview(Long id, Review reviewDetails) {
        Review review = getReviewById(id);

        if (reviewDetails.getRating() != 0) {
            validateRating(reviewDetails.getRating());
            review.setRating(reviewDetails.getRating());
        }
        if (reviewDetails.getComment() != null) {
            review.setComment(reviewDetails.getComment());
        }

        return reviewRepository.save(review);
    }

    /**
     * Supprime un avis
     */
    public void deleteReview(Long id) {
        Review review = getReviewById(id);
        reviewRepository.delete(review);
    }

    /**
     * Recupere tous les avis
     */
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    /**
     * Valide les donnees d'un avis
     */
    private void validateReview(Review review) {
        if (review.getUserId() == null) {
            throw new InvalidReviewException("L'ID utilisateur est requis");
        }
        if (review.getRestaurantId() == null && review.getOrderId() == null) {
            throw new InvalidReviewException("Un avis doit concerner un restaurant ou une commande");
        }
        validateRating(review.getRating());
    }

    /**
     * Valide la note
     */
    private void validateRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new InvalidReviewException("La note doit etre entre 1 et 5");
        }
    }
}
