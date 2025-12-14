package com.example.quoteassistant.application.model;

/**
 * Represents a button option displayed to the user for guided selection.
 */
public class ButtonOption {
    private String label;  // Display text
    private String value;  // Actual value to send
    
    public ButtonOption() {
    }
    
    public ButtonOption(String label, String value) {
        this.label = label;
        this.value = value;
    }
    
    // Getters and Setters
    public String getLabel() {
        return label;
    }
    
    public void setLabel(String label) {
        this.label = label;
    }
    
    public String getValue() {
        return value;
    }
    
    public void setValue(String value) {
        this.value = value;
    }
}
