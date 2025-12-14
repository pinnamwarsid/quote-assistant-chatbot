package com.example.quoteassistant.application;

import com.example.quoteassistant.application.model.ChatMessage;
import com.example.quoteassistant.application.model.ChatResponse;
import com.example.quoteassistant.domain.model.*;
import com.example.quoteassistant.domain.repository.*;
import com.example.quoteassistant.integration.OpenAIClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core service that orchestrates the quote generation conversation flow.
 * Implements state machine logic with deterministic input handling and AI fallback.
 */
@Service
public class ChatService {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);
    
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OpportunityRepository opportunityRepository;
    private final LocationRepository locationRepository;
    private final CategoryRepository categoryRepository;
    private final QuoteRepository quoteRepository;
    private final OpenAIClient openAIClient;
    
    // Session storage (in-memory, can be replaced with Redis for production)
    private final Map<String, ChatSession> sessions = new ConcurrentHashMap<>();
    
    public ChatService(
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            OpportunityRepository opportunityRepository,
            LocationRepository locationRepository,
            CategoryRepository categoryRepository,
            QuoteRepository quoteRepository,
            OpenAIClient openAIClient) {
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.opportunityRepository = opportunityRepository;
        this.locationRepository = locationRepository;
        this.categoryRepository = categoryRepository;
        this.quoteRepository = quoteRepository;
        this.openAIClient = openAIClient;
    }
    
    /**
     * Main entry point for processing user messages.
     * Handles input deterministically before falling back to AI.
     */
    public ChatResponse processMessage(String sessionId, String userMessage) {
        logger.info("Processing message for session {}: {}", sessionId, userMessage);
        
        // Get or create session
        ChatSession session = sessions.computeIfAbsent(sessionId, k -> new ChatSession());
        
        // Add user message to history
        session.addMessage(ChatMessage.userMessage(userMessage));
        
        // Process input and generate response
        ChatResponse response = handleInput(session, userMessage);
        
        // Add bot response to history
        session.addMessage(ChatMessage.botMessage(response.getReply()));
        
        logger.info("Response for session {}: state={}, reply={}", 
            sessionId, response.getState(), response.getReply());
        
        return response;
    }
    
    /**
     * Handles user input with deterministic matching before AI fallback.
     * Order of processing:
     * 1. Command matching (restart, reset, etc.)
     * 2. Entity/button matching (based on current state)
     * 3. AI fallback (conversational response without state change)
     */
    private ChatResponse handleInput(ChatSession session, String userMessage) {
        String input = userMessage.trim();
        QuoteState currentState = session.getCurrentState();
        
        // 1. Check for command matches (restart, reset)
        if (isRestartCommand(input)) {
            return handleRestart(session);
        }
        
        // 2. Check for download command when quote is ready
        if (currentState == QuoteState.QUOTE_READY && isDownloadCommand(input)) {
            return handleDownload(session);
        }
        
        // 3. Handle greeting state
        if (currentState == QuoteState.GREETING && isGreeting(input)) {
            return handleGreeting(session);
        }
        
        // 4. Try to match entity based on current state
        ChatResponse entityResponse = tryMatchEntity(session, input);
        if (entityResponse != null) {
            return entityResponse;
        }
        
        // 5. Fallback to AI for conversational response (no state change)
        return generateAIFallbackResponse(session, input);
    }
    
    /**
     * Checks if input is a restart command.
     */
    private boolean isRestartCommand(String input) {
        String lower = input.toLowerCase();
        return lower.equals("restart") || lower.equals("reset") || 
               lower.equals("start over") || lower.equals("begin again");
    }
    
    /**
     * Checks if input is a download command.
     */
    private boolean isDownloadCommand(String input) {
        String lower = input.toLowerCase();
        return lower.contains("download") || lower.equals("get quote") || 
               lower.equals("show quote");
    }
    
    /**
     * Checks if input is a greeting.
     */
    private boolean isGreeting(String input) {
        String lower = input.toLowerCase();
        return lower.matches(".*(hi|hello|hey|greetings|good morning|good afternoon).*");
    }
    
    /**
     * Handles restart command.
     */
    private ChatResponse handleRestart(ChatSession session) {
        session.reset();
        ChatResponse response = new ChatResponse();
        response.setReply("Let's start fresh! " + QuoteState.GREETING.getDefaultMessage());
        response.setState(QuoteState.GREETING);
        return response;
    }
    
    /**
     * Handles greeting and transitions to product selection.
     */
    private ChatResponse handleGreeting(ChatSession session) {
        session.setCurrentState(QuoteState.AWAITING_PRODUCT);
        ChatResponse response = new ChatResponse();
        response.setReply("Welcome to Quote Assistant! I'll help you generate a quote. " +
                         QuoteState.AWAITING_PRODUCT.getDefaultMessage());
        response.setState(QuoteState.AWAITING_PRODUCT);
        
        // Add product buttons
        List<Product> products = productRepository.findByActiveTrue();
        products.forEach(p -> response.addButton(p.getName(), p.getId()));
        
        return response;
    }
    
    /**
     * Handles download command when quote is ready.
     */
    private ChatResponse handleDownload(ChatSession session) {
        ChatResponse response = new ChatResponse();
        response.setReply("Here's your quote! You can download it using the link below.");
        response.setState(QuoteState.QUOTE_READY);
        response.setQuoteId(session.getGeneratedQuoteId());
        response.setDownloadUrl(session.getDownloadUrl());
        response.addButton("Download Quote", session.getDownloadUrl());
        response.addButton("Restart", "restart");
        return response;
    }
    
    /**
     * Tries to match user input with expected entity based on current state.
     * Returns null if no match found.
     */
    private ChatResponse tryMatchEntity(ChatSession session, String input) {
        QuoteState currentState = session.getCurrentState();
        
        return switch (currentState) {
            case AWAITING_PRODUCT -> matchProduct(session, input);
            case AWAITING_CUSTOMER -> matchCustomer(session, input);
            case AWAITING_OPPORTUNITY -> matchOpportunity(session, input);
            case AWAITING_LOCATION -> matchLocation(session, input);
            case AWAITING_CATEGORY -> matchCategory(session, input);
            default -> null;
        };
    }
    
    /**
     * Tries to match input with a product.
     */
    private ChatResponse matchProduct(ChatSession session, String input) {
        // Try to find by ID first
        Optional<Product> productById = productRepository.findById(input);
        if (productById.isPresent()) {
            return selectProduct(session, productById.get());
        }
        
        // Try to find by name (case-insensitive)
        Optional<Product> productByName = productRepository.findByNameIgnoreCase(input);
        if (productByName.isPresent()) {
            return selectProduct(session, productByName.get());
        }
        
        return null;
    }
    
    /**
     * Selects a product and transitions to customer selection.
     */
    private ChatResponse selectProduct(ChatSession session, Product product) {
        session.setSelectedProductId(product.getId());
        session.setCurrentState(QuoteState.AWAITING_CUSTOMER);
        
        ChatResponse response = new ChatResponse();
        response.setReply(String.format("Great choice! You've selected %s. %s", 
            product.getName(), QuoteState.AWAITING_CUSTOMER.getDefaultMessage()));
        response.setState(QuoteState.AWAITING_CUSTOMER);
        
        // Add customer buttons
        List<Customer> customers = customerRepository.findByActiveTrue();
        customers.forEach(c -> response.addButton(c.getName(), c.getId()));
        
        return response;
    }
    
    /**
     * Tries to match input with a customer.
     */
    private ChatResponse matchCustomer(ChatSession session, String input) {
        Optional<Customer> customerById = customerRepository.findById(input);
        if (customerById.isPresent()) {
            return selectCustomer(session, customerById.get());
        }
        
        Optional<Customer> customerByName = customerRepository.findByNameIgnoreCase(input);
        if (customerByName.isPresent()) {
            return selectCustomer(session, customerByName.get());
        }
        
        return null;
    }
    
    /**
     * Selects a customer and transitions to opportunity selection.
     */
    private ChatResponse selectCustomer(ChatSession session, Customer customer) {
        session.setSelectedCustomerId(customer.getId());
        session.setCurrentState(QuoteState.AWAITING_OPPORTUNITY);
        
        ChatResponse response = new ChatResponse();
        response.setReply(String.format("Perfect! Customer: %s. %s", 
            customer.getName(), QuoteState.AWAITING_OPPORTUNITY.getDefaultMessage()));
        response.setState(QuoteState.AWAITING_OPPORTUNITY);
        
        // Add opportunity buttons
        List<Opportunity> opportunities = opportunityRepository.findAll();
        opportunities.forEach(o -> response.addButton(o.getName(), o.getId()));
        
        return response;
    }
    
    /**
     * Tries to match input with an opportunity.
     */
    private ChatResponse matchOpportunity(ChatSession session, String input) {
        Optional<Opportunity> opportunityById = opportunityRepository.findById(input);
        if (opportunityById.isPresent()) {
            return selectOpportunity(session, opportunityById.get());
        }
        
        Optional<Opportunity> opportunityByName = opportunityRepository.findByNameIgnoreCase(input);
        if (opportunityByName.isPresent()) {
            return selectOpportunity(session, opportunityByName.get());
        }
        
        return null;
    }
    
    /**
     * Selects an opportunity and transitions to location selection.
     */
    private ChatResponse selectOpportunity(ChatSession session, Opportunity opportunity) {
        session.setSelectedOpportunityId(opportunity.getId());
        session.setCurrentState(QuoteState.AWAITING_LOCATION);
        
        ChatResponse response = new ChatResponse();
        response.setReply(String.format("Excellent! Opportunity: %s. %s", 
            opportunity.getName(), QuoteState.AWAITING_LOCATION.getDefaultMessage()));
        response.setState(QuoteState.AWAITING_LOCATION);
        
        // Add location buttons
        List<Location> locations = locationRepository.findAll();
        locations.forEach(l -> response.addButton(l.getName(), l.getId()));
        
        return response;
    }
    
    /**
     * Tries to match input with a location.
     */
    private ChatResponse matchLocation(ChatSession session, String input) {
        Optional<Location> locationById = locationRepository.findById(input);
        if (locationById.isPresent()) {
            return selectLocation(session, locationById.get());
        }
        
        Optional<Location> locationByName = locationRepository.findByNameIgnoreCase(input);
        if (locationByName.isPresent()) {
            return selectLocation(session, locationByName.get());
        }
        
        return null;
    }
    
    /**
     * Selects a location and transitions to category selection.
     */
    private ChatResponse selectLocation(ChatSession session, Location location) {
        session.setSelectedLocationId(location.getId());
        session.setCurrentState(QuoteState.AWAITING_CATEGORY);
        
        ChatResponse response = new ChatResponse();
        response.setReply(String.format("Good! Location: %s. %s", 
            location.getName(), QuoteState.AWAITING_CATEGORY.getDefaultMessage()));
        response.setState(QuoteState.AWAITING_CATEGORY);
        
        // Add category buttons
        List<Category> categories = categoryRepository.findAll();
        categories.forEach(c -> response.addButton(c.getName(), c.getId()));
        
        return response;
    }
    
    /**
     * Tries to match input with a category.
     */
    private ChatResponse matchCategory(ChatSession session, String input) {
        Optional<Category> categoryById = categoryRepository.findById(input);
        if (categoryById.isPresent()) {
            return selectCategory(session, categoryById.get());
        }
        
        Optional<Category> categoryByName = categoryRepository.findByNameIgnoreCase(input);
        if (categoryByName.isPresent()) {
            return selectCategory(session, categoryByName.get());
        }
        
        return null;
    }
    
    /**
     * Selects a category and generates the quote.
     */
    private ChatResponse selectCategory(ChatSession session, Category category) {
        session.setSelectedCategoryId(category.getId());
        
        // Generate the quote
        Quote quote = generateQuote(session);
        session.setGeneratedQuoteId(quote.getId());
        session.setDownloadUrl(quote.getDownloadUrl());
        session.setCurrentState(QuoteState.QUOTE_READY);
        
        ChatResponse response = new ChatResponse();
        response.setReply(String.format("Fantastic! Category: %s. %s", 
            category.getName(), QuoteState.QUOTE_READY.getDefaultMessage()));
        response.setState(QuoteState.QUOTE_READY);
        response.setQuoteId(quote.getId());
        response.setDownloadUrl(quote.getDownloadUrl());
        
        response.addButton("Download Quote", quote.getDownloadUrl());
        response.addButton("Restart", "restart");
        
        return response;
    }
    
    /**
     * Generates a quote based on session selections.
     */
    private Quote generateQuote(ChatSession session) {
        Quote quote = new Quote();
        quote.setProductId(session.getSelectedProductId());
        quote.setCustomerId(session.getSelectedCustomerId());
        quote.setOpportunityId(session.getSelectedOpportunityId());
        quote.setLocationId(session.getSelectedLocationId());
        quote.setCategoryId(session.getSelectedCategoryId());
        quote.setTotalAmount(calculateQuoteAmount());
        quote.setDownloadUrl("/api/quotes/" + UUID.randomUUID() + "/download");
        quote.setStatus("DRAFT");
        
        return quoteRepository.save(quote);
    }
    
    /**
     * Calculates quote amount (dummy implementation).
     */
    private Double calculateQuoteAmount() {
        return 50000.0 + (Math.random() * 100000.0);
    }
    
    /**
     * Generates AI fallback response when input doesn't match expected entities.
     * State does NOT change during AI fallback.
     */
    private ChatResponse generateAIFallbackResponse(ChatSession session, String input) {
        QuoteState currentState = session.getCurrentState();
        String contextHint = getContextHint(currentState);
        
        String aiResponse = openAIClient.generateResponse(input, contextHint);
        
        ChatResponse response = new ChatResponse();
        response.setReply(aiResponse);
        response.setState(currentState); // State unchanged
        
        // Re-add the expected buttons
        addButtonsForState(response, currentState);
        
        return response;
    }
    
    /**
     * Provides context hint for AI based on current state.
     */
    private String getContextHint(QuoteState state) {
        return switch (state) {
            case GREETING -> "The user needs to provide a greeting to start.";
            case AWAITING_PRODUCT -> "We're waiting for the user to select a product from the available options.";
            case AWAITING_CUSTOMER -> "We're waiting for the user to select a customer from the available options.";
            case AWAITING_OPPORTUNITY -> "We're waiting for the user to select an opportunity from the available options.";
            case AWAITING_LOCATION -> "We're waiting for the user to select a location from the available options.";
            case AWAITING_CATEGORY -> "We're waiting for the user to select a category from the available options.";
            case QUOTE_READY -> "The quote has been generated and is ready for download.";
            case RESTART -> "The conversation is restarting.";
        };
    }
    
    /**
     * Adds appropriate buttons based on the current state.
     */
    private void addButtonsForState(ChatResponse response, QuoteState state) {
        switch (state) {
            case AWAITING_PRODUCT -> {
                List<Product> products = productRepository.findByActiveTrue();
                products.forEach(p -> response.addButton(p.getName(), p.getId()));
            }
            case AWAITING_CUSTOMER -> {
                List<Customer> customers = customerRepository.findByActiveTrue();
                customers.forEach(c -> response.addButton(c.getName(), c.getId()));
            }
            case AWAITING_OPPORTUNITY -> {
                List<Opportunity> opportunities = opportunityRepository.findAll();
                opportunities.forEach(o -> response.addButton(o.getName(), o.getId()));
            }
            case AWAITING_LOCATION -> {
                List<Location> locations = locationRepository.findAll();
                locations.forEach(l -> response.addButton(l.getName(), l.getId()));
            }
            case AWAITING_CATEGORY -> {
                List<Category> categories = categoryRepository.findAll();
                categories.forEach(c -> response.addButton(c.getName(), c.getId()));
            }
            case QUOTE_READY -> {
                response.addButton("Download Quote", "download");
                response.addButton("Restart", "restart");
            }
            default -> {}
        }
    }
    
    /**
     * Gets conversation history for a session.
     */
    public List<ChatMessage> getHistory(String sessionId) {
        ChatSession session = sessions.get(sessionId);
        return session != null ? session.getHistory() : new ArrayList<>();
    }
    
    /**
     * Inner class representing a chat session.
     */
    private static class ChatSession {
        private QuoteState currentState;
        private final List<ChatMessage> history;
        private String selectedProductId;
        private String selectedCustomerId;
        private String selectedOpportunityId;
        private String selectedLocationId;
        private String selectedCategoryId;
        private String generatedQuoteId;
        private String downloadUrl;
        
        public ChatSession() {
            this.currentState = QuoteState.GREETING;
            this.history = new ArrayList<>();
        }
        
        public void reset() {
            this.currentState = QuoteState.GREETING;
            this.selectedProductId = null;
            this.selectedCustomerId = null;
            this.selectedOpportunityId = null;
            this.selectedLocationId = null;
            this.selectedCategoryId = null;
            this.generatedQuoteId = null;
            this.downloadUrl = null;
        }
        
        public void addMessage(ChatMessage message) {
            this.history.add(message);
        }
        
        // Getters and Setters
        public QuoteState getCurrentState() { return currentState; }
        public void setCurrentState(QuoteState state) { this.currentState = state; }
        public List<ChatMessage> getHistory() { return history; }
        public String getSelectedProductId() { return selectedProductId; }
        public void setSelectedProductId(String id) { this.selectedProductId = id; }
        public String getSelectedCustomerId() { return selectedCustomerId; }
        public void setSelectedCustomerId(String id) { this.selectedCustomerId = id; }
        public String getSelectedOpportunityId() { return selectedOpportunityId; }
        public void setSelectedOpportunityId(String id) { this.selectedOpportunityId = id; }
        public String getSelectedLocationId() { return selectedLocationId; }
        public void setSelectedLocationId(String id) { this.selectedLocationId = id; }
        public String getSelectedCategoryId() { return selectedCategoryId; }
        public void setSelectedCategoryId(String id) { this.selectedCategoryId = id; }
        public String getGeneratedQuoteId() { return generatedQuoteId; }
        public void setGeneratedQuoteId(String id) { this.generatedQuoteId = id; }
        public String getDownloadUrl() { return downloadUrl; }
        public void setDownloadUrl(String url) { this.downloadUrl = url; }
    }
}
