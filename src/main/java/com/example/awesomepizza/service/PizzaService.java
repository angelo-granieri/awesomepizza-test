package com.example.awesomepizza.service;

import com.example.awesomepizza.model.Pizza;
import com.example.awesomepizza.repository.pizza.PizzaRepository;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PizzaService {

    private final PizzaRepository pizzaRepository;

    public PizzaService(PizzaRepository pizzaRepository) {
        this.pizzaRepository = pizzaRepository;
    }

    @Transactional
    public Pizza createPizza(Pizza pizza) {
        log.info("Creating new pizza: {}", pizza.getName());
        return pizzaRepository.save(pizza);
    }

    @Transactional(readOnly = true)
    public Optional<Pizza> getPizza(Long id) {
        log.debug("Fetching pizza with id: {}", id);
        return pizzaRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Pizza> getAllPizzas() {
        log.debug("Fetching all pizzas");
        return pizzaRepository.findAll();
    }

    @Transactional
    public Optional<Pizza> updatePizza(Long id, Pizza pizzaDetails) {
        log.info("Updating pizza id: {}", id);
        return pizzaRepository.findById(id).map(existingPizza -> {
            if (pizzaDetails.getName() != null) {
                existingPizza.setName(pizzaDetails.getName());
            }
            if (pizzaDetails.getDough() != null) {
                existingPizza.setDough(pizzaDetails.getDough());
            }
            if (pizzaDetails.getIngredients() != null) {
                existingPizza.setIngredients(pizzaDetails.getIngredients());
            }
            return pizzaRepository.save(existingPizza);
        });
    }

    @Transactional
    public void deletePizza(Long id) {
        log.info("Deleting pizza id: {}", id);
        pizzaRepository.deleteById(id);
    }
}
