package com.example.awesomepizza.repository.pizza;

import com.example.awesomepizza.model.Pizza;
import java.util.List;
import java.util.Optional;

public interface PizzaRepository {
    Pizza save(Pizza pizza);
    Optional<Pizza> findById(Long id);
    Optional<Pizza> findByNameIgnoreCase(String name);
    List<Pizza> findAll();
    void deleteById(Long id);
}
