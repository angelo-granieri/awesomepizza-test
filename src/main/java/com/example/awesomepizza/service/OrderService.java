package com.example.awesomepizza.service;

import com.example.awesomepizza.model.Order;
import com.example.awesomepizza.model.OrderPizza;
import com.example.awesomepizza.model.OrderStatus;
import com.example.awesomepizza.model.Pizza;
import com.example.awesomepizza.repository.order.OrderRepository;
import com.example.awesomepizza.repository.pizza.PizzaRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final PizzaRepository pizzaRepository;

    public OrderService(OrderRepository orderRepository, PizzaRepository pizzaRepository) {
        this.orderRepository = orderRepository;
        this.pizzaRepository = pizzaRepository;
    }

    @Transactional
    public Order placeOrder(Order order) {
        log.info("Request to place new order");
        if (order.getPizzas() == null || order.getPizzas().isEmpty()) {
            log.error("Order placement failed: no pizzas in order");
            throw new IllegalArgumentException("An order must contain at least one pizza.");
        }

        // Validate/Populate pizzas from Menu
        for (OrderPizza item : order.getPizzas()) {
            Optional<Pizza> menuPizza = pizzaRepository.findByNameIgnoreCase(item.getName());
            if (menuPizza.isPresent()) {
                // Determine if custom overrides are present? 
                // Requirement: "should be added to list as-is" if found.
                // Or "custom pizza fully defined... always excluding name/dough..." 
                // Wait, if I find it in menu, I should probably use the menu definition unless customer wants customization?
                // User says: "chosen from the entities in Pizzas table... OR custom pizza fully defined".
                // Simplest: If name matches Menu, use Menu. If name doesn't match, Check Custom.
                // What if name matches Menu but user sent custom parameters? User didn't specify.
                // Assuming "found by case-insensitive name, should be added to list as-is" implies usage of Menu values.
                Pizza menu = menuPizza.get();
                item.setDough(menu.getDough());
                item.setIngredients(new ArrayList<>(menu.getIngredients()));
            } else {
                // Check if custom pizza is fully defined
                if (item.getDough() == null || item.getIngredients() == null || item.getIngredients().isEmpty()) {
                     throw new IllegalArgumentException("Pizza '" + item.getName() + "' not found in menu and not fully defined (dough/ingredients missing).");
                }
                // If fully defined, proceed as custom pizza
            }
            // IMPORTANT: Set the back-reference for JPA relationship
            item.setOrder(order);
        }

        // Force status to PENDING on creation, regardless of input
        order.setStatus(OrderStatus.PENDING);
        Order savedOrder = orderRepository.save(order);
        log.info("Order placed successfully with ID: {}", savedOrder.getId());
        return savedOrder;
    }

    @Transactional(readOnly = true)
    public Optional<Order> getOrder(Long id) {
        log.debug("Fetching order with ID: {}", id);
        return orderRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders(OrderStatus status) {
        log.debug("Fetching all orders with status: {}", status);
        if (status != null) {
            return orderRepository.findAllByStatusOrderByCreatedAtAsc(status);
        }
        return orderRepository.findAll();
    }

    @Transactional
    public Optional<Order> updateOrder(Long id, Order orderDetails) {
        log.info("Request to update order id: {}, details: {}", id, orderDetails);
        return orderRepository
            .findById(id)
            .map(existingOrder -> {
                if (orderDetails.getStatus() != null) {
                    log.info("Updating order {} status from {} to {}", id, existingOrder.getStatus(), orderDetails.getStatus());
                    existingOrder.setStatus(orderDetails.getStatus());
                }
                return orderRepository.save(existingOrder);
            });
    }
}
