package com.example.awesomepizza.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.awesomepizza.model.Pizza;
import com.example.awesomepizza.repository.pizza.PizzaRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PizzaServiceTest {

    @Mock
    private PizzaRepository pizzaRepository;

    @InjectMocks
    private PizzaService pizzaService;

    private Pizza testPizza;

    @BeforeEach
    void setUp() {
        testPizza = Pizza.builder()
            .id(1L)
            .name("Margherita")
            .dough("Standard")
            .ingredients(Arrays.asList("Tomato", "Mozzarella"))
            .build();
    }

    @Test
    void createPizza_ShouldSaveAndReturnPizza() {
        when(pizzaRepository.save(any(Pizza.class))).thenReturn(testPizza);

        Pizza created = pizzaService.createPizza(testPizza);

        assertNotNull(created);
        assertEquals("Margherita", created.getName());
        verify(pizzaRepository).save(any(Pizza.class));
    }

    @Test
    void getPizza_ShouldReturnPizza_WhenFound() {
        when(pizzaRepository.findById(1L)).thenReturn(Optional.of(testPizza));

        Optional<Pizza> found = pizzaService.getPizza(1L);

        assertTrue(found.isPresent());
        assertEquals("Margherita", found.get().getName());
    }

    @Test
    void getPizza_ShouldReturnEmpty_WhenNotFound() {
        when(pizzaRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Pizza> found = pizzaService.getPizza(99L);

        assertTrue(found.isEmpty());
    }

    @Test
    void getAllPizzas_ShouldReturnList() {
        when(pizzaRepository.findAll()).thenReturn(Arrays.asList(testPizza));

        List<Pizza> pizzas = pizzaService.getAllPizzas();

        assertEquals(1, pizzas.size());
        assertEquals("Margherita", pizzas.get(0).getName());
    }

    @Test
    void updatePizza_ShouldUpdateFields_WhenFound() {
        when(pizzaRepository.findById(1L)).thenReturn(Optional.of(testPizza));
        when(pizzaRepository.save(any(Pizza.class))).thenAnswer(i -> i.getArguments()[0]);

        Pizza updateDetails = new Pizza();
        updateDetails.setName("Diavola");
        
        Optional<Pizza> updated = pizzaService.updatePizza(1L, updateDetails);

        assertTrue(updated.isPresent());
        assertEquals("Diavola", updated.get().getName());
        assertEquals("Standard", updated.get().getDough()); // Unchanged
    }

    @Test
    void deletePizza_ShouldCallDelete() {
        doNothing().when(pizzaRepository).deleteById(1L);

        pizzaService.deletePizza(1L);

        verify(pizzaRepository).deleteById(1L);
    }
}
