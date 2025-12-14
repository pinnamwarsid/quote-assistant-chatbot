package com.example.quoteassistant.config;

import com.example.quoteassistant.domain.model.*;
import com.example.quoteassistant.domain.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

/**
 * Loads seed data from JSON files on application startup.
 * Enabled/disabled via application.properties (app.seed.enabled).
 */
@Component
public class DataSeeder implements ApplicationRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);
    
    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;
    
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OpportunityRepository opportunityRepository;
    private final LocationRepository locationRepository;
    private final CategoryRepository categoryRepository;
    private final ObjectMapper objectMapper;
    
    public DataSeeder(
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            OpportunityRepository opportunityRepository,
            LocationRepository locationRepository,
            CategoryRepository categoryRepository,
            ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.opportunityRepository = opportunityRepository;
        this.locationRepository = locationRepository;
        this.categoryRepository = categoryRepository;
        this.objectMapper = objectMapper;
    }
    
    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!seedEnabled) {
            logger.info("Data seeding is disabled");
            return;
        }
        
        logger.info("Starting data seeding...");
        
        try {
            seedProducts();
            seedCustomers();
            seedOpportunities();
            seedLocations();
            seedCategories();
            
            logger.info("Data seeding completed successfully");
        } catch (Exception e) {
            logger.error("Error during data seeding", e);
            throw e;
        }
    }
    
    private void seedProducts() throws Exception {
        if (productRepository.count() > 0) {
            logger.info("Products already exist, skipping seed");
            return;
        }
        
        logger.info("Seeding products...");
        InputStream is = new ClassPathResource("seed/products.json").getInputStream();
        List<Product> products = objectMapper.readValue(is, new TypeReference<List<Product>>() {});
        productRepository.saveAll(products);
        logger.info("Seeded {} products", products.size());
    }
    
    private void seedCustomers() throws Exception {
        if (customerRepository.count() > 0) {
            logger.info("Customers already exist, skipping seed");
            return;
        }
        
        logger.info("Seeding customers...");
        InputStream is = new ClassPathResource("seed/customers.json").getInputStream();
        List<Customer> customers = objectMapper.readValue(is, new TypeReference<List<Customer>>() {});
        customerRepository.saveAll(customers);
        logger.info("Seeded {} customers", customers.size());
    }
    
    private void seedOpportunities() throws Exception {
        if (opportunityRepository.count() > 0) {
            logger.info("Opportunities already exist, skipping seed");
            return;
        }
        
        logger.info("Seeding opportunities...");
        InputStream is = new ClassPathResource("seed/opportunities.json").getInputStream();
        List<Opportunity> opportunities = objectMapper.readValue(is, new TypeReference<List<Opportunity>>() {});
        opportunityRepository.saveAll(opportunities);
        logger.info("Seeded {} opportunities", opportunities.size());
    }
    
    private void seedLocations() throws Exception {
        if (locationRepository.count() > 0) {
            logger.info("Locations already exist, skipping seed");
            return;
        }
        
        logger.info("Seeding locations...");
        InputStream is = new ClassPathResource("seed/locations.json").getInputStream();
        List<Location> locations = objectMapper.readValue(is, new TypeReference<List<Location>>() {});
        locationRepository.saveAll(locations);
        logger.info("Seeded {} locations", locations.size());
    }
    
    private void seedCategories() throws Exception {
        if (categoryRepository.count() > 0) {
            logger.info("Categories already exist, skipping seed");
            return;
        }
        
        logger.info("Seeding categories...");
        InputStream is = new ClassPathResource("seed/categories.json").getInputStream();
        List<Category> categories = objectMapper.readValue(is, new TypeReference<List<Category>>() {});
        categoryRepository.saveAll(categories);
        logger.info("Seeded {} categories", categories.size());
    }
}
