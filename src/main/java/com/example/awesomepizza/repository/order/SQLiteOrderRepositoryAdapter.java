package com.example.awesomepizza.repository.order;

import com.example.awesomepizza.model.Order;
import com.example.awesomepizza.model.OrderStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile({"sqlite", "default"})
public class SQLiteOrderRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderRepository springDataOrderRepository;

    public SQLiteOrderRepositoryAdapter(
        SpringDataOrderRepository springDataOrderRepository
    ) {
        this.springDataOrderRepository = springDataOrderRepository;
    }

    @Override
    public Order save(Order order) {
        return springDataOrderRepository.save(order);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return springDataOrderRepository.findById(id);
    }

    @Override
    public List<Order> findAllByStatusOrderByCreatedAtAsc(OrderStatus status) {
        return springDataOrderRepository.findAllByStatusOrderByCreatedAtAsc(
            status
        );
    }

    @Override
    public List<Order> findAll() {
        return springDataOrderRepository.findAll();
    }
}
