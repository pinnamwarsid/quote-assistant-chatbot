package com.example.quoteassistant.application.model;

import java.time.LocalDateTime;

/**
 * Represents a single message in the chat conversation.
 * Used to maintain conversation history in the session.
 */
public class ChatMessage {
    private String sender; // "user" or "bot"
    private String content;
    private LocalDateTime timestamp;
    
    public ChatMessage() {
        this.timestamp = LocalDateTime.now();
    }
    
    public ChatMessage(String sender, String content) {
        this.sender = sender;
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public String getSender() {
        return sender;
    }
    
    public void setSender(String sender) {
        this.sender = sender;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public static ChatMessage userMessage(String content) {
        return new ChatMessage("user", content);
    }
    
    public static ChatMessage botMessage(String content) {
        return new ChatMessage("bot", content);
    }
}
