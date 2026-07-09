package com.example.interest_back.service;

import com.example.interest_back.model.Customer;
import com.example.interest_back.repository.CustomerRepository;
import com.example.interest_back.exception.CustomAppException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;

    public Customer createCustomer(Customer customer) {
        customer.setCustomerCode("CUST-" + System.currentTimeMillis());
        customer.setStatus("ACTIVE");
        return customerRepository.save(customer);
    }

    public Page<Customer> getAllCustomers(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size);
        if (search != null && !search.trim().isEmpty()) {
            return customerRepository.findByNameContainingIgnoreCaseOrPhoneContaining(search, search, pageable);
        }
        return customerRepository.findAll(pageable);
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomAppException("வாடிக்கையாளர் விவரம் கிடைக்கவில்லை / Customer not found!", HttpStatus.NOT_FOUND));
    }
}