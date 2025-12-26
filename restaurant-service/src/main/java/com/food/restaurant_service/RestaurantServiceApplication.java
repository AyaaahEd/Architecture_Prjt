package com.food.restaurant_service;

import com.food.restaurant_service.entities.MenuItem;
import com.food.restaurant_service.entities.Restaurant;
import com.food.restaurant_service.repositories.MenuItemRepository;
import com.food.restaurant_service.repositories.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
@EnableDiscoveryClient
public class RestaurantServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(RestaurantServiceApplication.class, args);
	}

	@Bean
	CommandLineRunner start(RestaurantRepository restRepo, MenuItemRepository menuRepo) {
		return args -> {
			// Création Resto 1
			Restaurant r1 = new Restaurant(null, "Sushi House", "123 Rue A", true, null);
			r1 = restRepo.save(r1);

			menuRepo.save(new MenuItem(null, "Sushi Saumon", "6 pieces", 5.50, true, r1));
			menuRepo.save(new MenuItem(null, "Maki Avocat", "6 pieces", 4.00, true, r1));

			// Création Resto 2
			Restaurant r2 = new Restaurant(null, "Burger King", "456 Rue B", true, null);
			r2 = restRepo.save(r2);

			menuRepo.save(new MenuItem(null, "Whopper", "Le classique", 8.00, true, r2));
			menuRepo.save(new MenuItem(null, "Frites", "Moyenne", 2.50, true, r2));
		};
	}
}
