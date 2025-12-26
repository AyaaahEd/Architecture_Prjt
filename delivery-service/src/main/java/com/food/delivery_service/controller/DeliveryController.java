package com.food.delivery_service.controller;

import com.food.delivery_service.entities.Delivery;
import com.food.delivery_service.enums.DeliveryStatus;
import com.food.delivery_service.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    /**
     * POST /api/deliveries - Creer une nouvelle livraison
     */
    @PostMapping
    public ResponseEntity<Delivery> createDelivery(@RequestBody Delivery delivery) {
        Delivery created = deliveryService.createDelivery(delivery);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * GET /api/deliveries - Liste toutes les livraisons
     */
    @GetMapping
    public ResponseEntity<List<Delivery>> getAllDeliveries() {
        return ResponseEntity.ok(deliveryService.getAllDeliveries());
    }

    /**
     * GET /api/deliveries/pending - Livraisons en attente d'assignation
     */
    @GetMapping("/pending")
    public ResponseEntity<List<Delivery>> getPendingDeliveries() {
        return ResponseEntity.ok(deliveryService.getPendingDeliveries());
    }

    /**
     * GET /api/deliveries/{id} - Details d'une livraison
     */
    @GetMapping("/{id}")
    public ResponseEntity<Delivery> getDeliveryById(@PathVariable Long id) {
        return ResponseEntity.ok(deliveryService.getDeliveryById(id));
    }

    /**
     * GET /api/deliveries/order/{orderId} - Livraison par commande
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Delivery> getDeliveryByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(deliveryService.getDeliveryByOrderId(orderId));
    }

    /**
     * GET /api/deliveries/driver/{driverId} - Livraisons d'un livreur
     */
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<Delivery>> getDeliveriesByDriver(@PathVariable Long driverId) {
        return ResponseEntity.ok(deliveryService.getDeliveriesByDriver(driverId));
    }

    /**
     * GET /api/deliveries/status/{status} - Livraisons par statut
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Delivery>> getDeliveriesByStatus(@PathVariable DeliveryStatus status) {
        return ResponseEntity.ok(deliveryService.getDeliveriesByStatus(status));
    }

    /**
     * PUT /api/deliveries/{id}/assign - Assigner un livreur
     */
    @PutMapping("/{id}/assign")
    public ResponseEntity<Delivery> assignDriver(
            @PathVariable Long id,
            @RequestBody Map<String, Object> assignRequest) {
        Long driverId = Long.valueOf(assignRequest.get("driverId").toString());
        String driverName = (String) assignRequest.get("driverName");
        return ResponseEntity.ok(deliveryService.assignDriver(id, driverId, driverName));
    }

    /**
     * POST /api/deliveries/{id}/pickup - Marquer comme recuperee
     */
    @PostMapping("/{id}/pickup")
    public ResponseEntity<Delivery> pickUpOrder(@PathVariable Long id) {
        return ResponseEntity.ok(deliveryService.pickUpOrder(id));
    }

    /**
     * POST /api/deliveries/{id}/start - Demarrer la livraison
     */
    @PostMapping("/{id}/start")
    public ResponseEntity<Delivery> startDelivery(@PathVariable Long id) {
        return ResponseEntity.ok(deliveryService.startDelivery(id));
    }

    /**
     * POST /api/deliveries/{id}/complete - Completer la livraison
     */
    @PostMapping("/{id}/complete")
    public ResponseEntity<Delivery> completeDelivery(@PathVariable Long id) {
        return ResponseEntity.ok(deliveryService.completeDelivery(id));
    }

    /**
     * PUT /api/deliveries/{id}/location - Mettre a jour la position
     */
    @PutMapping("/{id}/location")
    public ResponseEntity<Delivery> updateLocation(
            @PathVariable Long id,
            @RequestBody Map<String, String> locationRequest) {
        String location = locationRequest.get("location");
        return ResponseEntity.ok(deliveryService.updateLocation(id, location));
    }
}
