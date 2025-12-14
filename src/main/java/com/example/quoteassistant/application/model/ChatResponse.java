package com.example.quoteassistant.application.model;

import com.example.quoteassistant.application.QuoteState;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the response sent back to the client after processing a chat message.
 */
public class ChatResponse {
    private String reply;
    private List<ButtonOption> buttons;
    private QuoteState state;
    private String quoteId;      // Set when quote is generated
    private String downloadUrl;   // Set when quote is ready
    
    public ChatResponse() {
        this.buttons = new ArrayList<>();
    }
    
    public ChatResponse(String reply, QuoteState state) {
        this.reply = reply;
        this.state = state;
        this.buttons = new ArrayList<>();
    }
    
    // Getters and Setters
    public String getReply() {
        return reply;
    }
    
    public void setReply(String reply) {
        this.reply = reply;
    }
    
    public List<ButtonOption> getButtons() {
        return buttons;
    }
    
    public void setButtons(List<ButtonOption> buttons) {
        this.buttons = buttons;
    }
    
    public void addButton(ButtonOption button) {
        this.buttons.add(button);
    }
    
    public void addButton(String label, String value) {
        this.buttons.add(new ButtonOption(label, value));
    }
    
    public QuoteState getState() {
        return state;
    }
    
    public void setState(QuoteState state) {
        this.state = state;
    }
    
    public String getQuoteId() {
        return quoteId;
    }
    
    public void setQuoteId(String quoteId) {
        this.quoteId = quoteId;
    }
    
    public String getDownloadUrl() {
        return downloadUrl;
    }
    
    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
}
