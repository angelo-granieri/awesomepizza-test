package com.example.awesomepizza.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.awesomepizza.model.Customer;
import com.example.awesomepizza.repository.customer.CustomerRepository;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = Customer.builder()
                .id(1L)
                .name("John Doe")
                .email("john@example.com")
                .address("123 Street")
                .phoneNumber("555-0123")
                .build();
    }

    @Test
    void registerCustomer_ShouldSaveAndReturn() {
        when(customerRepository.save(any(Customer.class))).thenReturn(testCustomer);

        Customer created = customerService.registerCustomer(testCustomer);

        assertNotNull(created);
        assertEquals("john@example.com", created.getEmail());
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void getCustomer_ShouldReturnCustomer_WhenFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));

        Optional<Customer> result = customerService.getCustomer(1L);

        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getName());
    }

    @Test
    void getCustomerByEmail_ShouldReturnCustomer() {
        when(customerRepository.findByEmail("john@example.com")).thenReturn(Optional.of(testCustomer));

        Optional<Customer> result = customerService.getCustomerByEmail("john@example.com");

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void getAllCustomers_ShouldReturnList() {
        when(customerRepository.findAll()).thenReturn(Collections.singletonList(testCustomer));

        List<Customer> customers = customerService.getAllCustomers();

        assertFalse(customers.isEmpty());
        assertEquals(1, customers.size());
    }

    @Test
    void updateCustomer_ShouldUpdateFields() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(customerRepository.save(any(Customer.class))).thenAnswer(i -> i.getArguments()[0]);

        Customer updateInfo = Customer.builder().address("456 Avenue").build();

        Optional<Customer> result = customerService.updateCustomer(1L, updateInfo);

        assertTrue(result.isPresent());
        assertEquals("456 Avenue", result.get().getAddress());
        assertEquals("John Doe", result.get().getName()); // Unchanged
    }

    @Test
    void deleteCustomer_ShouldCallDelete() {
        doNothing().when(customerRepository).deleteById(1L);

        customerService.deleteCustomer(1L);

        verify(customerRepository).deleteById(1L);
    }
}
