package com.example.awesomepizza.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.awesomepizza.model.Pizza;
import com.example.awesomepizza.service.PizzaService;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class PizzaControllerTest {

    private MockMvc mockMvc;

    private PizzaService pizzaService;

    private Pizza testPizza;

    @BeforeEach
    void setUp() {
        pizzaService = mock(PizzaService.class);
        PizzaController pizzaController = new PizzaController(pizzaService);
        mockMvc = MockMvcBuilders.standaloneSetup(pizzaController).build();

        testPizza = Pizza.builder()
            .id(1L)
            .name("Margherita")
            .dough("Standard")
            .ingredients(Arrays.asList("Tomato", "Mozzarella"))
            .build();
    }

    @Test
    void createPizza_ShouldReturnCreatedPizza() throws Exception {
        given(pizzaService.createPizza(any(Pizza.class))).willReturn(testPizza);

        mockMvc
            .perform(
                post("/api/v1/pizzas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"name\":\"Margherita\", \"dough\":\"Standard\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name", is("Margherita")))
            .andExpect(jsonPath("$.dough", is("Standard")));
    }

    @Test
    void getPizza_ShouldReturnPizza_WhenFound() throws Exception {
        given(pizzaService.getPizza(1L)).willReturn(Optional.of(testPizza));

        mockMvc
            .perform(
                get("/api/v1/pizzas/1")
                    .contentType(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name", is("Margherita")));
    }

    @Test
    void getPizza_ShouldReturnNotFound_WhenNotFound() throws Exception {
        given(pizzaService.getPizza(99L)).willReturn(Optional.empty());

        mockMvc
            .perform(
                get("/api/v1/pizzas/99")
                    .contentType(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isNotFound());
    }

    @Test
    void getAllPizzas_ShouldReturnList() throws Exception {
        given(pizzaService.getAllPizzas()).willReturn(List.of(testPizza));

        mockMvc
            .perform(
                get("/api/v1/pizzas")
                    .contentType(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].name", is("Margherita")));
    }

    @Test
    void updatePizza_ShouldReturnUpdatedPizza() throws Exception {
        Pizza updatedPizza = Pizza.builder()
            .id(1L)
            .name("Diavola")
            .dough("Thin")
            .ingredients(Arrays.asList("Tomato"))
            .build();
        given(pizzaService.updatePizza(eq(1L), any(Pizza.class))).willReturn(Optional.of(updatedPizza));

        mockMvc
            .perform(
                put("/api/v1/pizzas/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"name\":\"Diavola\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name", is("Diavola")));
    }

    @Test
    void updatePizza_ShouldReturnNotFound_WhenNotFound() throws Exception {
        given(pizzaService.updatePizza(eq(99L), any(Pizza.class))).willReturn(Optional.empty());

        mockMvc
            .perform(
                put("/api/v1/pizzas/99")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"name\":\"Diavola\"}")
            )
            .andExpect(status().isNotFound());
    }

    @Test
    void deletePizza_ShouldReturnNoContent() throws Exception {
        doNothing().when(pizzaService).deletePizza(1L);

        mockMvc
            .perform(
                delete("/api/v1/pizzas/1")
            )
            .andExpect(status().isNoContent());
    }
}
