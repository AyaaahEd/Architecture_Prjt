package com.food.restaurant_service.config;


import com.food.restaurant_service.entities.MenuItem;
import com.food.restaurant_service.entities.Restaurant;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

@Configuration
public class RestConfig implements RepositoryRestConfigurer {
    @Override
    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
        config.exposeIdsFor(Restaurant.class);
        config.exposeIdsFor(MenuItem.class);
    }
}
