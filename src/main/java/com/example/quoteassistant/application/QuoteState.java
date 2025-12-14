package com.example.quoteassistant.application;

/**
 * Enum representing the different states in the quote generation flow.
 * Each state represents a step in the conversation and determines what input is expected next.
 */
public enum QuoteState {
    /**
     * Initial state when conversation starts.
     * Expected input: Any greeting message (Hi, Hello, etc.)
     * Next state: AWAITING_PRODUCT
     */
    GREETING("Welcome! Let's start creating your quote."),
    
    /**
     * Waiting for product selection.
     * Expected input: Product name or ID
     * Next state: AWAITING_CUSTOMER
     */
    AWAITING_PRODUCT("Great! Which product are you interested in?"),
    
    /**
     * Waiting for customer selection.
     * Expected input: Customer name or ID
     * Next state: AWAITING_OPPORTUNITY
     */
    AWAITING_CUSTOMER("Perfect! Please select a customer."),
    
    /**
     * Waiting for opportunity selection.
     * Expected input: Opportunity name or ID
     * Next state: AWAITING_LOCATION
     */
    AWAITING_OPPORTUNITY("Excellent! Now, choose the opportunity."),
    
    /**
     * Waiting for location selection.
     * Expected input: Location name or ID
     * Next state: AWAITING_CATEGORY
     */
    AWAITING_LOCATION("Good! Where will this project be located?"),
    
    /**
     * Waiting for category selection.
     * Expected input: Category name or ID
     * Next state: QUOTE_READY
     */
    AWAITING_CATEGORY("Almost there! Select a quote category."),
    
    /**
     * Quote has been generated successfully.
     * Expected input: Download command
     * Next state: RESTART
     */
    QUOTE_READY("Your quote is ready! You can download it now."),
    
    /**
     * Flow restart state.
     * Expected input: Restart/reset command or new greeting
     * Next state: GREETING
     */
    RESTART("Let's start fresh!");
    
    private final String defaultMessage;
    
    QuoteState(String defaultMessage) {
        this.defaultMessage = defaultMessage;
    }
    
    public String getDefaultMessage() {
        return defaultMessage;
    }
    
    /**
     * Determines the next state in the flow.
     * @return The next QuoteState
     */
    public QuoteState getNextState() {
        return switch (this) {
            case GREETING -> AWAITING_PRODUCT;
            case AWAITING_PRODUCT -> AWAITING_CUSTOMER;
            case AWAITING_CUSTOMER -> AWAITING_OPPORTUNITY;
            case AWAITING_OPPORTUNITY -> AWAITING_LOCATION;
            case AWAITING_LOCATION -> AWAITING_CATEGORY;
            case AWAITING_CATEGORY -> QUOTE_READY;
            case QUOTE_READY -> RESTART;
            case RESTART -> GREETING;
        };
    }
    
    /**
     * Checks if the current state expects a specific entity selection.
     * @return true if state requires entity selection
     */
    public boolean requiresEntitySelection() {
        return this == AWAITING_PRODUCT || 
               this == AWAITING_CUSTOMER || 
               this == AWAITING_OPPORTUNITY || 
               this == AWAITING_LOCATION || 
               this == AWAITING_CATEGORY;
    }
    
    /**
     * Gets the entity type expected for the current state.
     * @return The entity type name (e.g., "product", "customer")
     */
    public String getExpectedEntityType() {
        return switch (this) {
            case AWAITING_PRODUCT -> "product";
            case AWAITING_CUSTOMER -> "customer";
            case AWAITING_OPPORTUNITY -> "opportunity";
            case AWAITING_LOCATION -> "location";
            case AWAITING_CATEGORY -> "category";
            default -> null;
        };
    }
}
