package com.example.quoteassistant.domain.repository;

import com.example.quoteassistant.domain.model.Opportunity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OpportunityRepository extends MongoRepository<Opportunity, String> {
    Optional<Opportunity> findByNameIgnoreCase(String name);
}
