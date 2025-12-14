package com.example.quoteassistant.api;

import com.example.quoteassistant.application.ChatService;
import com.example.quoteassistant.application.model.ChatRequest;
import com.example.quoteassistant.application.model.ChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST API controller for chat interactions.
 * Provides programmatic access to the chatbot.
 */
@RestController
@RequestMapping("/v1/chat")
public class ChatRestController {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatRestController.class);
    
    private final ChatService chatService;
    
    public ChatRestController(ChatService chatService) {
        this.chatService = chatService;
    }
    
    /**
     * Main endpoint for chat interactions.
     * 
     * @param request Chat request containing message and session ID
     * @return Chat response with reply, buttons, and state
     */
    @PostMapping("/ask")
    public ResponseEntity<ChatResponse> ask(@RequestBody ChatRequest request) {
        logger.info("Received chat request: sessionId={}, message={}", 
            request.getSessionId(), request.getMessage());
        
        if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            ChatResponse errorResponse = new ChatResponse();
            errorResponse.setReply("Please provide a message.");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        if (request.getSessionId() == null || request.getSessionId().trim().isEmpty()) {
            ChatResponse errorResponse = new ChatResponse();
            errorResponse.setReply("Session ID is required.");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        try {
            ChatResponse response = chatService.processMessage(
                request.getSessionId(), 
                request.getMessage()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error processing chat request", e);
            ChatResponse errorResponse = new ChatResponse();
            errorResponse.setReply("An error occurred processing your request. Please try again.");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Quote Assistant API is running");
    }
}
