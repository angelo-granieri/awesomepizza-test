package com.example.awesomepizza.service;

import com.example.awesomepizza.model.Customer;
import com.example.awesomepizza.repository.customer.CustomerRepository;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public Customer registerCustomer(Customer customer) {
        log.info("Registering new customer: {}", customer.getEmail());
        // Here we could check if email already exists
        return customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public Optional<Customer> getCustomer(Long id) {
        log.debug("Fetching customer id: {}", id);
        return customerRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Customer> getCustomerByEmail(String email) {
        log.debug("Fetching customer by email: {}", email);
        return customerRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        log.debug("Fetching all customers");
        return customerRepository.findAll();
    }

    @Transactional
    public Optional<Customer> updateCustomer(Long id, Customer customerDetails) {
        log.info("Updating customer id: {}", id);
        return customerRepository.findById(id).map(existingCustomer -> {
            if (customerDetails.getName() != null) {
                existingCustomer.setName(customerDetails.getName());
            }
            if (customerDetails.getAddress() != null) {
                existingCustomer.setAddress(customerDetails.getAddress());
            }
            if (customerDetails.getPhoneNumber() != null) {
                existingCustomer.setPhoneNumber(customerDetails.getPhoneNumber());
            }
            // Email is usually an identity field, maybe we don't allow updating it easily or without verification
            if (customerDetails.getEmail() != null) {
                existingCustomer.setEmail(customerDetails.getEmail());
            }
            return customerRepository.save(existingCustomer);
        });
    }

    @Transactional
    public void deleteCustomer(Long id) {
        log.info("Deleting customer id: {}", id);
        customerRepository.deleteById(id);
    }
}
