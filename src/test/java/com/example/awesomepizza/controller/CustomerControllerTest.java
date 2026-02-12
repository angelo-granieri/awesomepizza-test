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

import com.example.awesomepizza.model.Customer;
import com.example.awesomepizza.service.CustomerService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CustomerControllerTest {

    private MockMvc mockMvc;

    private CustomerService customerService;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        customerService = mock(CustomerService.class);
        CustomerController customerController = new CustomerController(customerService);
        mockMvc = MockMvcBuilders.standaloneSetup(customerController).build();

        testCustomer = Customer.builder()
            .id(1L)
            .name("John Doe")
            .email("john@example.com")
            .address("123 Street")
            .phoneNumber("555-0123")
            .build();
    }

    @Test
    void registerCustomer_ShouldReturnCreatedCustomer() throws Exception {
        given(customerService.registerCustomer(any(Customer.class))).willReturn(testCustomer);

        mockMvc
            .perform(
                post("/api/v1/customers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"name\":\"John Doe\", \"email\":\"john@example.com\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name", is("John Doe")))
            .andExpect(jsonPath("$.email", is("john@example.com")));
    }

    @Test
    void getCustomer_ShouldReturnCustomer_WhenFound() throws Exception {
        given(customerService.getCustomer(1L)).willReturn(Optional.of(testCustomer));

        mockMvc
            .perform(
                get("/api/v1/customers/1")
                    .contentType(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name", is("John Doe")));
    }

    @Test
    void getCustomer_ShouldReturnNotFound_WhenNotFound() throws Exception {
        given(customerService.getCustomer(99L)).willReturn(Optional.empty());

        mockMvc
            .perform(
                get("/api/v1/customers/99")
                    .contentType(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isNotFound());
    }

    @Test
    void getAllCustomers_ShouldReturnList() throws Exception {
        given(customerService.getAllCustomers()).willReturn(List.of(testCustomer));

        mockMvc
            .perform(
                get("/api/v1/customers")
                    .contentType(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].email", is("john@example.com")));
    }

    @Test
    void updateCustomer_ShouldReturnUpdatedCustomer() throws Exception {
        Customer updatedCustomer = Customer.builder()
            .id(1L)
            .name("Jane Doe")
            .email("john@example.com")
            .build();
            
        given(customerService.updateCustomer(eq(1L), any(Customer.class))).willReturn(Optional.of(updatedCustomer));

        mockMvc
            .perform(
                put("/api/v1/customers/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"name\":\"Jane Doe\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name", is("Jane Doe")));
    }

    @Test
    void updateCustomer_ShouldReturnNotFound_WhenNotFound() throws Exception {
        given(customerService.updateCustomer(eq(99L), any(Customer.class))).willReturn(Optional.empty());

        mockMvc
            .perform(
                put("/api/v1/customers/99")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"name\":\"Jane Doe\"}")
            )
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteCustomer_ShouldReturnNoContent() throws Exception {
        doNothing().when(customerService).deleteCustomer(1L);

        mockMvc
            .perform(
                delete("/api/v1/customers/1")
            )
            .andExpect(status().isNoContent());
    }
}
