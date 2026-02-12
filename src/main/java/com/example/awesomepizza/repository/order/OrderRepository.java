package com.example.awesomepizza.repository.order;

import com.example.awesomepizza.model.Order;
import com.example.awesomepizza.model.OrderStatus;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(Long id);
    List<Order> findAllByStatusOrderByCreatedAtAsc(OrderStatus status);
    List<Order> findAll();
}
