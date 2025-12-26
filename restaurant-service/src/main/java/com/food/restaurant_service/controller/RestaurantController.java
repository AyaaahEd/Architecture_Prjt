package com.food.restaurant_service.controller;

import com.food.restaurant_service.entities.MenuItem;
import com.food.restaurant_service.entities.Restaurant;
import com.food.restaurant_service.service.MenuItemService;
import com.food.restaurant_service.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private MenuItemService menuItemService;

    // ==================== ENDPOINTS RESTAURANTS ====================

    /**
     * GET /api/restaurants - Liste tous les restaurants
     */
    @GetMapping
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {
        return ResponseEntity.ok(restaurantService.getAllRestaurants());
    }

    /**
     * GET /api/restaurants/{id} - Récupère un restaurant par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Restaurant> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    /**
     * POST /api/restaurants - Crée un nouveau restaurant
     */
    @PostMapping
    public ResponseEntity<Restaurant> createRestaurant(@RequestBody Restaurant restaurant) {
        Restaurant created = restaurantService.createRestaurant(restaurant);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /api/restaurants/{id} - Met à jour un restaurant
     */
    @PutMapping("/{id}")
    public ResponseEntity<Restaurant> updateRestaurant(@PathVariable Long id, @RequestBody Restaurant restaurant) {
        return ResponseEntity.ok(restaurantService.updateRestaurant(id, restaurant));
    }

    /**
     * DELETE /api/restaurants/{id} - Supprime un restaurant
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {
        restaurantService.deleteRestaurant(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/restaurants/open - Liste les restaurants ouverts
     */
    @GetMapping("/open")
    public ResponseEntity<List<Restaurant>> getOpenRestaurants() {
        return ResponseEntity.ok(restaurantService.getOpenRestaurants());
    }

    /**
     * PATCH /api/restaurants/{id}/toggle - Ouvre/ferme un restaurant
     */
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Restaurant> toggleRestaurantStatus(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.toggleRestaurantStatus(id));
    }

    // ==================== ENDPOINTS MENU ====================

    /**
     * GET /api/restaurants/{id}/menu - Récupère le menu d'un restaurant
     */
    @GetMapping("/{id}/menu")
    public ResponseEntity<List<MenuItem>> getRestaurantMenu(@PathVariable Long id) {
        return ResponseEntity.ok(menuItemService.getMenuByRestaurant(id));
    }

    /**
     * GET /api/restaurants/{id}/menu/available - Items disponibles uniquement
     */
    @GetMapping("/{id}/menu/available")
    public ResponseEntity<List<MenuItem>> getAvailableMenuItems(@PathVariable Long id) {
        return ResponseEntity.ok(menuItemService.getAvailableItems(id));
    }

    /**
     * POST /api/restaurants/{id}/menu - Ajoute un item au menu
     */
    @PostMapping("/{id}/menu")
    public ResponseEntity<MenuItem> addMenuItem(@PathVariable Long id, @RequestBody MenuItem menuItem) {
        MenuItem created = menuItemService.addMenuItem(id, menuItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
