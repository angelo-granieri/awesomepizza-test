package com.example.awesomepizza.controller;

import com.example.awesomepizza.model.Order;
import com.example.awesomepizza.model.OrderStatus;
import com.example.awesomepizza.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Customer API: Place an order
    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody @Valid Order order) {
        log.info("API: placeOrder request");
        Order createdOrder = orderService.placeOrder(order);
        return ResponseEntity.ok(createdOrder);
    }

    // Customer API: Follow order status
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        log.debug("API: getOrder request for ID {}", id);
        return orderService
            .getOrder(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // Pizza Chef API: Get all orders, optionally filtered by status
    @GetMapping
    public ResponseEntity<List<Order>> getOrders(
        @RequestParam(required = false) OrderStatus status
    ) {
        log.debug("API: getOrders request, status filter: {}", status);
        return ResponseEntity.ok(orderService.getAllOrders(status));
    }

    // Pizza Chef API: Update order (e.g. status change)
    @PatchMapping("/{id}")
    public ResponseEntity<Order> updateOrder(
        @PathVariable Long id,
        @RequestBody Order order
    ) {
        log.info("API: updateOrder request for id {}", id);
        return orderService
            .updateOrder(id, order)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
