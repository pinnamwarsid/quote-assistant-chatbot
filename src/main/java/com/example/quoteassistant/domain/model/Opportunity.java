package com.example.quoteassistant.domain.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;

/**
 * Represents a business opportunity for a customer.
 */
@Document(collection = "opportunities")
public class Opportunity {
    @Id
    private String id;
    private String name;
    private String description;
    private String customerId;
    private String status; // OPEN, IN_PROGRESS, WON, LOST
    private Double estimatedValue;
    private LocalDate expectedCloseDate;
    
    public Opportunity() {
    }
    
    public Opportunity(String name, String description, String customerId) {
        this.name = name;
        this.description = description;
        this.customerId = customerId;
        this.status = "OPEN";
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Double getEstimatedValue() {
        return estimatedValue;
    }
    
    public void setEstimatedValue(Double estimatedValue) {
        this.estimatedValue = estimatedValue;
    }
    
    public LocalDate getExpectedCloseDate() {
        return expectedCloseDate;
    }
    
    public void setExpectedCloseDate(LocalDate expectedCloseDate) {
        this.expectedCloseDate = expectedCloseDate;
    }
}
