package com.example.quoteassistant;

import com.example.quoteassistant.application.ChatService;
import com.example.quoteassistant.application.QuoteState;
import com.example.quoteassistant.application.model.ChatResponse;
import com.example.quoteassistant.domain.model.*;
import com.example.quoteassistant.domain.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
class ChatServiceTest {
    
    @Autowired
    private ChatService chatService;
    
    @MockBean
    private ProductRepository productRepository;
    
    @MockBean
    private CustomerRepository customerRepository;
    
    @MockBean
    private OpportunityRepository opportunityRepository;
    
    @MockBean
    private LocationRepository locationRepository;
    
    @MockBean
    private CategoryRepository categoryRepository;
    
    @MockBean
    private QuoteRepository quoteRepository;
    
    private String sessionId;
    private Product testProduct;
    private Customer testCustomer;
    private Opportunity testOpportunity;
    private Location testLocation;
    private Category testCategory;
    
    @BeforeEach
    void setUp() {
        sessionId = UUID.randomUUID().toString();
        
        // Setup test data
        testProduct = new Product("Insurance", "Test Insurance", "Financial");
        testProduct.setId("prod-1");
        testProduct.setActive(true);
        
        testCustomer = new Customer("Amazon India", "E-Commerce", "India");
        testCustomer.setId("cust-1");
        testCustomer.setActive(true);
        
        testOpportunity = new Opportunity("Cloud Migration", "Test Migration", "cust-1");
        testOpportunity.setId("opp-1");
        
        testLocation = new Location("Mumbai", "Mumbai", "India");
        testLocation.setId("loc-1");
        
        testCategory = new Category("Premium", "Premium tier", "PREMIUM");
        testCategory.setId("cat-1");
        
        // Mock repository responses
        when(productRepository.findByActiveTrue()).thenReturn(Arrays.asList(testProduct));
        when(productRepository.findById("prod-1")).thenReturn(Optional.of(testProduct));
        when(productRepository.findByNameIgnoreCase("Insurance")).thenReturn(Optional.of(testProduct));
        
        when(customerRepository.findByActiveTrue()).thenReturn(Arrays.asList(testCustomer));
        when(customerRepository.findById("cust-1")).thenReturn(Optional.of(testCustomer));
        when(customerRepository.findByNameIgnoreCase("Amazon India")).thenReturn(Optional.of(testCustomer));
        
        when(opportunityRepository.findAll()).thenReturn(Arrays.asList(testOpportunity));
        when(opportunityRepository.findById("opp-1")).thenReturn(Optional.of(testOpportunity));
        when(opportunityRepository.findByNameIgnoreCase("Cloud Migration")).thenReturn(Optional.of(testOpportunity));
        
        when(locationRepository.findAll()).thenReturn(Arrays.asList(testLocation));
        when(locationRepository.findById("loc-1")).thenReturn(Optional.of(testLocation));
        when(locationRepository.findByNameIgnoreCase("Mumbai")).thenReturn(Optional.of(testLocation));
        
        when(categoryRepository.findAll()).thenReturn(Arrays.asList(testCategory));
        when(categoryRepository.findById("cat-1")).thenReturn(Optional.of(testCategory));
        when(categoryRepository.findByNameIgnoreCase("Premium")).thenReturn(Optional.of(testCategory));
        
        when(quoteRepository.save(any(Quote.class))).thenAnswer(invocation -> {
            Quote quote = invocation.getArgument(0);
            quote.setId("quote-1");
            return quote;
        });
    }
    
    @Test
    void testGreeting() {
        ChatResponse response = chatService.processMessage(sessionId, "Hello");
        
        assertNotNull(response);
        assertEquals(QuoteState.AWAITING_PRODUCT, response.getState());
        assertTrue(response.getReply().contains("Welcome"));
        assertFalse(response.getButtons().isEmpty());
    }
    
    @Test
    void testProductSelection() {
        // Start with greeting
        chatService.processMessage(sessionId, "Hi");
        
        // Select product
        ChatResponse response = chatService.processMessage(sessionId, "Insurance");
        
        assertNotNull(response);
        assertEquals(QuoteState.AWAITING_CUSTOMER, response.getState());
        assertTrue(response.getReply().contains("Insurance"));
        assertFalse(response.getButtons().isEmpty());
    }
    
    @Test
    void testCustomerSelection() {
        chatService.processMessage(sessionId, "Hello");
        chatService.processMessage(sessionId, "Insurance");
        
        ChatResponse response = chatService.processMessage(sessionId, "Amazon India");
        
        assertNotNull(response);
        assertEquals(QuoteState.AWAITING_OPPORTUNITY, response.getState());
        assertTrue(response.getReply().contains("Amazon India"));
    }
    
    @Test
    void testCompleteFlow() {
        // Complete the entire flow
        chatService.processMessage(sessionId, "Hi");
        chatService.processMessage(sessionId, "Insurance");
        chatService.processMessage(sessionId, "Amazon India");
        chatService.processMessage(sessionId, "Cloud Migration");
        chatService.processMessage(sessionId, "Mumbai");
        
        ChatResponse finalResponse = chatService.processMessage(sessionId, "Premium");
        
        assertNotNull(finalResponse);
        assertEquals(QuoteState.QUOTE_READY, finalResponse.getState());
        assertNotNull(finalResponse.getQuoteId());
        assertNotNull(finalResponse.getDownloadUrl());
    }
    
    @Test
    void testRestartCommand() {
        chatService.processMessage(sessionId, "Hello");
        chatService.processMessage(sessionId, "Insurance");
        
        ChatResponse response = chatService.processMessage(sessionId, "restart");
        
        assertNotNull(response);
        assertEquals(QuoteState.GREETING, response.getState());
        assertTrue(response.getReply().contains("fresh"));
    }
    
    @Test
    void testCaseInsensitiveMatching() {
        chatService.processMessage(sessionId, "hi");
        
        ChatResponse response = chatService.processMessage(sessionId, "insurance");
        
        assertNotNull(response);
        assertEquals(QuoteState.AWAITING_CUSTOMER, response.getState());
    }
}
