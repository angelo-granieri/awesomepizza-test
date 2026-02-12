package com.example.awesomepizza.repository.pizza;

import com.example.awesomepizza.model.Pizza;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile({"sqlite", "default"})
public class SQLitePizzaRepositoryAdapter implements PizzaRepository {

    private final SpringDataPizzaRepository springDataPizzaRepository;

    public SQLitePizzaRepositoryAdapter(SpringDataPizzaRepository springDataPizzaRepository) {
        this.springDataPizzaRepository = springDataPizzaRepository;
    }

    @Override
    public Pizza save(Pizza pizza) {
        return springDataPizzaRepository.save(pizza);
    }

    @Override
    public Optional<Pizza> findById(Long id) {
        return springDataPizzaRepository.findById(id);
    }

    @Override
    public Optional<Pizza> findByNameIgnoreCase(String name) {
        return springDataPizzaRepository.findByNameIgnoreCase(name);
    }

    @Override
    public List<Pizza> findAll() {
        return springDataPizzaRepository.findAll();
    }

    @Override
    public void deleteById(Long id) {
        springDataPizzaRepository.deleteById(id);
    }
}
