package com.food.order_service.service;

import com.food.order_service.entities.Order;
import com.food.order_service.entities.OrderItem;
import com.food.order_service.enums.OrderStatus;
import com.food.order_service.exception.InvalidOrderException;
import com.food.order_service.exception.ResourceNotFoundException;
import com.food.order_service.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    /**
     * Cree une nouvelle commande
     */
    public Order createOrder(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new InvalidOrderException("La commande doit contenir au moins un article");
        }
        if (order.getUserId() == null) {
            throw new InvalidOrderException("L'ID utilisateur est requis");
        }
        if (order.getRestaurantId() == null) {
            throw new InvalidOrderException("L'ID restaurant est requis");
        }
        if (order.getDeliveryAddress() == null || order.getDeliveryAddress().isBlank()) {
            throw new InvalidOrderException("L'adresse de livraison est requise");
        }

        // Associer les items a la commande
        for (OrderItem item : order.getItems()) {
            item.setOrder(order);
        }

        // Calculer le total
        order.recalculateTotal();
        order.setStatus(OrderStatus.PENDING);
        order.setOrderTime(LocalDateTime.now());

        return orderRepository.save(order);
    }

    /**
     * Recupere une commande par son ID
     */
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande", id));
    }

    /**
     * Recupere toutes les commandes d'un utilisateur
     */
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    /**
     * Recupere toutes les commandes d'un restaurant
     */
    public List<Order> getOrdersByRestaurant(Long restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }

    /**
     * Recupere les commandes par statut
     */
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    /**
     * Met a jour le statut d'une commande
     */
    public Order updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = getOrderById(id);

        // Validation des transitions de statut
        validateStatusTransition(order.getStatus(), newStatus);

        order.setStatus(newStatus);

        // Si la commande est confirmee, estimer le temps de livraison
        if (newStatus == OrderStatus.CONFIRMED) {
            order.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(45));
        }

        return orderRepository.save(order);
    }

    /**
     * Annule une commande
     */
    public Order cancelOrder(Long id) {
        Order order = getOrderById(id);

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new InvalidOrderException("Impossible d'annuler une commande deja livree");
        }
        if (order.getStatus() == OrderStatus.IN_DELIVERY) {
            throw new InvalidOrderException("Impossible d'annuler une commande en cours de livraison");
        }

        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    /**
     * Recupere toutes les commandes
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    /**
     * Valide les transitions de statut
     */
    private void validateStatusTransition(OrderStatus current, OrderStatus next) {
        // Regles de transition
        switch (current) {
            case PENDING:
                if (next != OrderStatus.CONFIRMED && next != OrderStatus.CANCELLED) {
                    throw new InvalidOrderException("Une commande en attente ne peut qu'etre confirmee ou annulee");
                }
                break;
            case CONFIRMED:
                if (next != OrderStatus.PREPARING && next != OrderStatus.CANCELLED) {
                    throw new InvalidOrderException(
                            "Une commande confirmee ne peut qu'etre mise en preparation ou annulee");
                }
                break;
            case PREPARING:
                if (next != OrderStatus.READY && next != OrderStatus.CANCELLED) {
                    throw new InvalidOrderException(
                            "Une commande en preparation ne peut qu'etre marquee prete ou annulee");
                }
                break;
            case READY:
                if (next != OrderStatus.IN_DELIVERY) {
                    throw new InvalidOrderException("Une commande prete ne peut qu'etre mise en livraison");
                }
                break;
            case IN_DELIVERY:
                if (next != OrderStatus.DELIVERED) {
                    throw new InvalidOrderException("Une commande en livraison ne peut qu'etre marquee livree");
                }
                break;
            case DELIVERED:
            case CANCELLED:
                throw new InvalidOrderException("Impossible de modifier le statut d'une commande terminee");
        }
    }
}
