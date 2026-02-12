package com.example.awesomepizza.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.awesomepizza.model.Order;
import com.example.awesomepizza.model.OrderStatus;
import com.example.awesomepizza.service.OrderService;
import com.example.awesomepizza.exception.GlobalExceptionHandler;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class OrderControllerTest {

    private MockMvc mockMvc;

    private OrderService orderService;

    private Order testOrder;

    @BeforeEach
    void setUp() {
        orderService = mock(OrderService.class);
        OrderController orderController = new OrderController(orderService);
        mockMvc = MockMvcBuilders.standaloneSetup(orderController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        testOrder = Order.builder()
            .id(1L)
            .status(OrderStatus.PENDING)
            .build();
    }

    @Test
    void placeOrder_ShouldReturnCreatedOrder() throws Exception {
        given(orderService.placeOrder(any(Order.class))).willReturn(testOrder);

        String orderJson = """
            {
                "customer": {
                    "name": "Jane Doe",
                    "email": "jane@example.com"
                },
                "pizzas": [
                    { "name": "Margherita", "dough": "Standard", "ingredients": ["Tomato", "Mozzarella"] }
                ]
            }
            """;

        mockMvc
            .perform(
                post("/api/v1/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(orderJson)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.status", is("PENDING")));
    }

    @Test
    void placeOrder_ShouldReturnBadRequest_WhenServiceThrowsException() throws Exception {
        given(orderService.placeOrder(any(Order.class))).willThrow(
            new IllegalArgumentException("Invalid pizza order")
        );

        String orderJson = """
            {
                "pizzas": [
                    { "name": "Unknown Pizza" }
                ]
            }
            """;

        mockMvc
            .perform(
                post("/api/v1/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(orderJson)
            )
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", is("Invalid pizza order")));
    }

    @Test
    void getOrder_ShouldReturnOrder_WhenFound() throws Exception {
        given(orderService.getOrder(1L)).willReturn(
            Optional.of(testOrder)
        );

        mockMvc
            .perform(
                get("/api/v1/orders/1").contentType(
                    MediaType.APPLICATION_JSON
                )
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(1)));
    }

    @Test
    void getOrder_ShouldReturnNotFound_WhenNotFound() throws Exception {
        given(orderService.getOrder(99L)).willReturn(Optional.empty());

        mockMvc
            .perform(
                get("/api/v1/orders/99").contentType(
                    MediaType.APPLICATION_JSON
                )
            )
            .andExpect(status().isNotFound());
    }

    @Test
    void getOrders_ShouldReturnList() throws Exception {
        given(orderService.getAllOrders(OrderStatus.PENDING)).willReturn(List.of(testOrder));

        mockMvc
            .perform(
                get("/api/v1/orders?status=PENDING").contentType(
                    MediaType.APPLICATION_JSON
                )
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].status", is("PENDING")));
    }

    @Test
    void updateOrder_ShouldReturnOrder_WhenFound() throws Exception {
        testOrder.setStatus(OrderStatus.IN_PROGRESS);
        given(orderService.updateOrder(eq(1L), any(Order.class))).willReturn(
            Optional.of(testOrder)
        );

        mockMvc
            .perform(
                patch("/api/v1/orders/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"status\":\"IN_PROGRESS\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status", is("IN_PROGRESS")));
    }

    @Test
    void updateOrder_ShouldReturnNotFound_WhenNotFound() throws Exception {
        given(orderService.updateOrder(eq(999L), any(Order.class))).willReturn(
            Optional.empty()
        );

        mockMvc
            .perform(
                patch("/api/v1/orders/999")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"status\":\"IN_PROGRESS\"}")
            )
            .andExpect(status().isNotFound());
    }
}
