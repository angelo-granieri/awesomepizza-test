package com.example.awesomepizza.controller;

import com.example.awesomepizza.model.Pizza;
import com.example.awesomepizza.service.PizzaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/pizzas")
public class PizzaController {

    private final PizzaService pizzaService;

    public PizzaController(PizzaService pizzaService) {
        this.pizzaService = pizzaService;
    }

    @PostMapping
    public ResponseEntity<Pizza> createPizza(@RequestBody @Valid Pizza pizza) {
        log.info("API: createPizza request");
        return ResponseEntity.ok(pizzaService.createPizza(pizza));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pizza> getPizza(@PathVariable Long id) {
        log.debug("API: getPizza request id {}", id);
        return pizzaService
            .getPizza(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Pizza>> getAllPizzas() {
        log.debug("API: getAllPizzas request");
        return ResponseEntity.ok(pizzaService.getAllPizzas());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pizza> updatePizza(
        @PathVariable Long id,
        @RequestBody Pizza pizza
    ) {
        log.info("API: updatePizza request id {}", id);
        return pizzaService
            .updatePizza(id, pizza)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePizza(@PathVariable Long id) {
        log.info("API: deletePizza request id {}", id);
        pizzaService.deletePizza(id);
        return ResponseEntity.noContent().build();
    }
}
