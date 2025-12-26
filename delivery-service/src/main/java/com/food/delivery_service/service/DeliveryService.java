package com.food.delivery_service.service;

import com.food.delivery_service.entities.Delivery;
import com.food.delivery_service.enums.DeliveryStatus;
import com.food.delivery_service.exception.InvalidDeliveryException;
import com.food.delivery_service.exception.ResourceNotFoundException;
import com.food.delivery_service.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class DeliveryService {

    @Autowired
    private DeliveryRepository deliveryRepository;

    /**
     * Cree une nouvelle livraison pour une commande
     */
    public Delivery createDelivery(Delivery delivery) {
        if (delivery.getOrderId() == null) {
            throw new InvalidDeliveryException("L'ID de la commande est requis");
        }

        // Verifier qu'une livraison n'existe pas deja pour cette commande
        if (deliveryRepository.findByOrderId(delivery.getOrderId()).isPresent()) {
            throw new InvalidDeliveryException("Une livraison existe deja pour cette commande");
        }

        delivery.setStatus(DeliveryStatus.PENDING);
        delivery.setCreatedTime(LocalDateTime.now());

        return deliveryRepository.save(delivery);
    }

    /**
     * Recupere une livraison par son ID
     */
    public Delivery getDeliveryById(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livraison", id));
    }

    /**
     * Recupere la livraison d'une commande
     */
    public Delivery getDeliveryByOrderId(Long orderId) {
        return deliveryRepository.findByOrderId(orderId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Aucune livraison trouvee pour la commande " + orderId));
    }

    /**
     * Recupere toutes les livraisons d'un livreur
     */
    public List<Delivery> getDeliveriesByDriver(Long driverId) {
        return deliveryRepository.findByDriverId(driverId);
    }

    /**
     * Recupere les livraisons par statut
     */
    public List<Delivery> getDeliveriesByStatus(DeliveryStatus status) {
        return deliveryRepository.findByStatus(status);
    }

    /**
     * Assigne un livreur a une livraison
     */
    public Delivery assignDriver(Long deliveryId, Long driverId, String driverName) {
        Delivery delivery = getDeliveryById(deliveryId);

        if (delivery.getStatus() != DeliveryStatus.PENDING) {
            throw new InvalidDeliveryException("Seule une livraison en attente peut etre assignee");
        }

        delivery.setDriverId(driverId);
        delivery.setDriverName(driverName);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setAssignedTime(LocalDateTime.now());
        delivery.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(30));

        return deliveryRepository.save(delivery);
    }

    /**
     * Marque la commande comme recuperee
     */
    public Delivery pickUpOrder(Long deliveryId) {
        Delivery delivery = getDeliveryById(deliveryId);

        if (delivery.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new InvalidDeliveryException("La livraison doit etre assignee avant la recuperation");
        }

        delivery.setStatus(DeliveryStatus.PICKED_UP);
        delivery.setPickedUpTime(LocalDateTime.now());

        return deliveryRepository.save(delivery);
    }

    /**
     * Met la livraison en transit
     */
    public Delivery startDelivery(Long deliveryId) {
        Delivery delivery = getDeliveryById(deliveryId);

        if (delivery.getStatus() != DeliveryStatus.PICKED_UP) {
            throw new InvalidDeliveryException("La commande doit etre recuperee avant de demarrer la livraison");
        }

        delivery.setStatus(DeliveryStatus.IN_TRANSIT);

        return deliveryRepository.save(delivery);
    }

    /**
     * Complete la livraison
     */
    public Delivery completeDelivery(Long deliveryId) {
        Delivery delivery = getDeliveryById(deliveryId);

        if (delivery.getStatus() != DeliveryStatus.IN_TRANSIT) {
            throw new InvalidDeliveryException("La livraison doit etre en transit pour etre completee");
        }

        delivery.setStatus(DeliveryStatus.DELIVERED);
        delivery.setDeliveredTime(LocalDateTime.now());

        return deliveryRepository.save(delivery);
    }

    /**
     * Met a jour la position du livreur
     */
    public Delivery updateLocation(Long deliveryId, String location) {
        Delivery delivery = getDeliveryById(deliveryId);
        delivery.setCurrentLocation(location);
        return deliveryRepository.save(delivery);
    }

    /**
     * Recupere toutes les livraisons
     */
    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    /**
     * Recupere les livraisons en attente (pour assign)
     */
    public List<Delivery> getPendingDeliveries() {
        return deliveryRepository.findByStatus(DeliveryStatus.PENDING);
    }
}
