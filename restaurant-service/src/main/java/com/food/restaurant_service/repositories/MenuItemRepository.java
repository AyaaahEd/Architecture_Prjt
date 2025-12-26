package com.food.restaurant_service.repositories;


import com.food.restaurant_service.entities.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

// Cela va créer l'URL : http://localhost:8081/menuItems
@RepositoryRestResource(path = "menuItems")
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
}
