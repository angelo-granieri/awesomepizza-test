package com.example.awesomepizza.repository.pizza;

import com.example.awesomepizza.model.Pizza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataPizzaRepository extends JpaRepository<Pizza, Long> {
    java.util.Optional<Pizza> findByNameIgnoreCase(String name);
}
