package com.example.quoteassistant.domain.repository;

import com.example.quoteassistant.domain.model.Customer;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends MongoRepository<Customer, String> {
    Optional<Customer> findByNameIgnoreCase(String name);
    List<Customer> findByActiveTrue();
}
