package com.example.quoteassistant.domain.repository;

import com.example.quoteassistant.domain.model.Location;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationRepository extends MongoRepository<Location, String> {
    Optional<Location> findByNameIgnoreCase(String name);
}
