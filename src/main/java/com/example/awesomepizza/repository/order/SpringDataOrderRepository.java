package com.example.awesomepizza.repository.order;

import com.example.awesomepizza.model.Order;
import com.example.awesomepizza.model.OrderStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataOrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByStatusOrderByCreatedAtAsc(OrderStatus status);
}
