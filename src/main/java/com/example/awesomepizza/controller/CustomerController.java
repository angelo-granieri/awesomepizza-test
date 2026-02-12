package com.example.awesomepizza.controller;

import com.example.awesomepizza.model.Customer;
import com.example.awesomepizza.service.CustomerService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<Customer> registerCustomer(
        @RequestBody @Valid Customer customer
    ) {
        log.info("API: registerCustomer request");
        return ResponseEntity.ok(customerService.registerCustomer(customer));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomer(@PathVariable Long id) {
        log.debug("API: getCustomer request id {}", id);
        return customerService
            .getCustomer(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        log.debug("API: getAllCustomers request");
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(
        @PathVariable Long id,
        @RequestBody Customer customer
    ) {
        log.info("API: updateCustomer request id {}", id);
        return customerService
            .updateCustomer(id, customer)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        log.info("API: deleteCustomer request id {}", id);
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
