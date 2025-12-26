package com.food.restaurant_service.service;

import com.food.restaurant_service.entities.MenuItem;
import com.food.restaurant_service.entities.Restaurant;
import com.food.restaurant_service.exception.ResourceNotFoundException;
import com.food.restaurant_service.repositories.MenuItemRepository;
import com.food.restaurant_service.repositories.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MenuItemService {

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    /**
     * Récupère tous les items du menu d'un restaurant
     */
    public List<MenuItem> getMenuByRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", restaurantId));
        return restaurant.getMenuItems();
    }

    /**
     * Récupère un item par son ID
     */
    public MenuItem getMenuItemById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", id));
    }

    /**
     * Ajoute un item au menu d'un restaurant
     */
    public MenuItem addMenuItem(Long restaurantId, MenuItem menuItem) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", restaurantId));

        menuItem.setRestaurant(restaurant);
        return menuItemRepository.save(menuItem);
    }

    /**
     * Met à jour un item du menu
     */
    public MenuItem updateMenuItem(Long id, MenuItem menuItemDetails) {
        MenuItem menuItem = getMenuItemById(id);

        menuItem.setName(menuItemDetails.getName());
        menuItem.setDescription(menuItemDetails.getDescription());
        menuItem.setPrice(menuItemDetails.getPrice());
        menuItem.setAvailable(menuItemDetails.isAvailable());

        return menuItemRepository.save(menuItem);
    }

    /**
     * Supprime un item du menu
     */
    public void deleteMenuItem(Long id) {
        MenuItem menuItem = getMenuItemById(id);
        menuItemRepository.delete(menuItem);
    }

    /**
     * Récupère uniquement les items disponibles d'un restaurant
     */
    public List<MenuItem> getAvailableItems(Long restaurantId) {
        return getMenuByRestaurant(restaurantId).stream()
                .filter(MenuItem::isAvailable)
                .toList();
    }

    /**
     * Change la disponibilité d'un item
     */
    public MenuItem toggleAvailability(Long id) {
        MenuItem menuItem = getMenuItemById(id);
        menuItem.setAvailable(!menuItem.isAvailable());
        return menuItemRepository.save(menuItem);
    }
}
