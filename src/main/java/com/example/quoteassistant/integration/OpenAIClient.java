package com.example.quoteassistant.integration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Wrapper for Spring AI OpenAI integration.
 * Provides conversational fallback when user input doesn't match expected entities.
 */
@Component
public class OpenAIClient {
    
    private static final Logger logger = LoggerFactory.getLogger(OpenAIClient.class);
    
    private static final String SYSTEM_PROMPT = """
            You are a helpful, professional, and concise Quote Assistant for an IT services company.
            You are currently assisting the user in a multi-step quote generation process.
            
            Your role is to:
            - Provide brief, conversational, and encouraging responses
            - Answer questions about the quote generation process
            - Guide users when they seem confused or ask for help
            - Never make selections on behalf of the user
            - Never advance the conversation flow (the system handles that)
            - Keep responses under 2-3 sentences
            - Maintain a friendly, professional tone
            
            Important: You cannot select products, customers, or other entities for the user.
            You can only provide information and guidance.
            """;
    
    private final ChatClient chatClient;
    
    public OpenAIClient(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }
    
    /**
     * Generates a conversational response using OpenAI when user input doesn't match expected entities.
     * 
     * @param userMessage The user's message
     * @param contextHint Optional context about the current state (e.g., "We're selecting a product")
     * @return AI-generated response
     */
    public String generateResponse(String userMessage, String contextHint) {
        try {
            logger.debug("Calling OpenAI with message: {} and context: {}", userMessage, contextHint);
            
            String enhancedContext = contextHint != null 
                ? SYSTEM_PROMPT + "\n\nCurrent context: " + contextHint
                : SYSTEM_PROMPT;
            
            List<Message> messages = List.of(
                new SystemMessage(enhancedContext),
                new UserMessage(userMessage)
            );
            
            Prompt prompt = new Prompt(messages);
            String response = chatClient.prompt(prompt)
                .call()
                .content();
            
            logger.debug("OpenAI response: {}", response);
            return response;
            
        } catch (Exception e) {
            logger.error("Error calling OpenAI: {}", e.getMessage(), e);
            return "I'm having trouble processing that right now. Could you try rephrasing or selecting from the available options?";
        }
    }
    
    /**
     * Generates a response without additional context.
     * 
     * @param userMessage The user's message
     * @return AI-generated response
     */
    public String generateResponse(String userMessage) {
        return generateResponse(userMessage, null);
    }
}
