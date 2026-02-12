package com.example.awesomepizza.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.awesomepizza.model.Order;
import com.example.awesomepizza.model.OrderPizza;
import com.example.awesomepizza.model.OrderStatus;
import com.example.awesomepizza.model.Pizza;
import com.example.awesomepizza.repository.order.OrderRepository;
import com.example.awesomepizza.repository.pizza.PizzaRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PizzaRepository pizzaRepository;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;
    private OrderPizza testPizzaItem;

    @BeforeEach
    void setUp() {
        testPizzaItem = OrderPizza.builder()
            .id(1L)
            .name("Margherita")
            .dough("Standard")
            .ingredients(new ArrayList<>(List.of("Tomato")))
            .build();
        
        testOrder = Order.builder()
            .id(1L)
            .status(OrderStatus.PENDING)
            .pizzas(new ArrayList<>(List.of(testPizzaItem)))
            .build();
    }

    @Test
    void placeOrder_ShouldSaveAndReturnOrder_WhenCustomPizzaIsValid() {
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(1L);
            return o;
        });
        when(pizzaRepository.findByNameIgnoreCase("Margherita")).thenReturn(Optional.empty());

        Order inputOrder = new Order();
        OrderPizza item = OrderPizza.builder()
            .name("Margherita")
            .dough("Standard")
            .ingredients(List.of("Tomato"))
            .build();
        inputOrder.setPizzas(List.of(item));
        
        Order createdOrder = orderService.placeOrder(inputOrder);

        assertNotNull(createdOrder);
        assertEquals(OrderStatus.PENDING, createdOrder.getStatus());
        // Verify back-reference
        assertEquals(createdOrder, createdOrder.getPizzas().get(0).getOrder());
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void placeOrder_ShouldUseMenuDetails_WhenPizzaInMenu() {
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        Pizza menuPizza = Pizza.builder()
            .name("Margherita")
            .dough("Soft")
            .ingredients(List.of("Mozzarella")) // Menu has Mozzarella
            .build();
            
        when(pizzaRepository.findByNameIgnoreCase("Margherita")).thenReturn(Optional.of(menuPizza));

        Order inputOrder = new Order();
        // Input has NO dough/ingredients, only name
        OrderPizza item = OrderPizza.builder().name("Margherita").build();
        inputOrder.setPizzas(List.of(item));
        
        Order createdOrder = orderService.placeOrder(inputOrder);
        
        // Assert that the item in the saved order has details from Menu
        OrderPizza savedItem = createdOrder.getPizzas().get(0);
        assertEquals("Soft", savedItem.getDough());
        assertEquals(List.of("Mozzarella"), savedItem.getIngredients());
        assertEquals(createdOrder, savedItem.getOrder());
    }

    @Test
    void placeOrder_ShouldThrowException_WhenNoPizzas() {
        Order inputOrder = new Order();
        // No pizzas set
        
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.placeOrder(inputOrder);
        });
        
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void placeOrder_ShouldThrowException_WhenCustomPizzaIncompleteAndNotInMenu() {
        when(pizzaRepository.findByNameIgnoreCase("Unknown")).thenReturn(Optional.empty());

        Order inputOrder = new Order();
        // Valid name, but missing dough/ingredients
        OrderPizza item = OrderPizza.builder().name("Unknown").build(); 
        inputOrder.setPizzas(List.of(item));
        
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.placeOrder(inputOrder);
        });
    }

    @Test
    void getOrder_ShouldReturnOrder_WhenFound() {
        when(orderRepository.findById(1L)).thenReturn(
            Optional.of(testOrder)
        );

        Optional<Order> result = orderService.getOrder(1L);

        assertTrue(result.isPresent());
        assertEquals(Long.valueOf(1L), result.get().getId());
    }

    @Test
    void getOrder_ShouldReturnEmpty_WhenNotFound() {
        when(orderRepository.findById(99L)).thenReturn(
            Optional.empty()
        );

        Optional<Order> result = orderService.getOrder(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    void getAllOrders_ShouldReturnList() {
        when(
            orderRepository.findAllByStatusOrderByCreatedAtAsc(
                OrderStatus.PENDING
            )
        ).thenReturn(List.of(testOrder));

        List<Order> orders = orderService.getAllOrders(OrderStatus.PENDING);

        assertFalse(orders.isEmpty());
        assertEquals(1, orders.size());
        assertEquals(OrderStatus.PENDING, orders.get(0).getStatus());
    }

    @Test
    void updateOrder_ShouldUpdateStatus() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        Order updateInfo = new Order();
        updateInfo.setStatus(OrderStatus.IN_PROGRESS);

        Optional<Order> result = orderService.updateOrder(1L, updateInfo);

        assertTrue(result.isPresent());
        assertEquals(OrderStatus.IN_PROGRESS, result.get().getStatus());
        assertEquals(OrderStatus.IN_PROGRESS, testOrder.getStatus());
    }

    @Test
    void updateOrder_ShouldReturnEmpty_WhenNotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        Order updateInfo = new Order();
        updateInfo.setStatus(OrderStatus.IN_PROGRESS);

        Optional<Order> result = orderService.updateOrder(1L, updateInfo);

        assertTrue(result.isEmpty());
        verify(orderRepository, never()).save(any());
    }
}
