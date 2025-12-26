package com.food.restaurant_service.service;

import com.food.restaurant_service.entities.Restaurant;
import com.food.restaurant_service.exception.ResourceNotFoundException;
import com.food.restaurant_service.repositories.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    /**
     * Récupère tous les restaurants
     */
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    /**
     * Récupère un restaurant par son ID
     */
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
    }

    /**
     * Crée un nouveau restaurant
     */
    public Restaurant createRestaurant(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }

    /**
     * Met à jour un restaurant existant
     */
    public Restaurant updateRestaurant(Long id, Restaurant restaurantDetails) {
        Restaurant restaurant = getRestaurantById(id);

        restaurant.setName(restaurantDetails.getName());
        restaurant.setAddress(restaurantDetails.getAddress());
        restaurant.setOpen(restaurantDetails.isOpen());

        return restaurantRepository.save(restaurant);
    }

    /**
     * Supprime un restaurant
     */
    public void deleteRestaurant(Long id) {
        Restaurant restaurant = getRestaurantById(id);
        restaurantRepository.delete(restaurant);
    }

    /**
     * Récupère tous les restaurants ouverts
     */
    public List<Restaurant> getOpenRestaurants() {
        return restaurantRepository.findAll().stream()
                .filter(Restaurant::isOpen)
                .toList();
    }

    /**
     * Ouvre ou ferme un restaurant
     */
    public Restaurant toggleRestaurantStatus(Long id) {
        Restaurant restaurant = getRestaurantById(id);
        restaurant.setOpen(!restaurant.isOpen());
        return restaurantRepository.save(restaurant);
    }
}
