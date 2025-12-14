package com.example.quoteassistant.api;

import com.example.quoteassistant.application.ChatService;
import com.example.quoteassistant.application.model.ChatRequest;
import com.example.quoteassistant.application.model.ChatResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.UUID;

/**
 * MVC controller for the web-based chat UI.
 * Renders Thymeleaf templates and handles form submissions.
 */
@Controller
public class ChatMvcController {
    
    private final ChatService chatService;
    
    public ChatMvcController(ChatService chatService) {
        this.chatService = chatService;
    }
    
    /**
     * Displays the chat UI page.
     */
    @GetMapping("/chat-ui")
    public String chatPage(HttpSession httpSession, Model model) {
        // Get or create session ID
        String sessionId = (String) httpSession.getAttribute("chatSessionId");
        if (sessionId == null) {
            sessionId = UUID.randomUUID().toString();
            httpSession.setAttribute("chatSessionId", sessionId);
        }
        
        model.addAttribute("sessionId", sessionId);
        model.addAttribute("history", chatService.getHistory(sessionId));
        return "chat";
    }
    
    /**
     * Handles AJAX chat message submissions.
     */
    @PostMapping("/chat-ui/message")
    @ResponseBody
    public ChatResponse sendMessage(
            @RequestParam String message,
            HttpSession httpSession) {
        
        String sessionId = (String) httpSession.getAttribute("chatSessionId");
        if (sessionId == null) {
            sessionId = UUID.randomUUID().toString();
            httpSession.setAttribute("chatSessionId", sessionId);
        }
        
        return chatService.processMessage(sessionId, message);
    }
    
    /**
     * Redirects root to chat UI.
     */
    @GetMapping("/")
    public String redirectToChat() {
        return "redirect:/chat-ui";
    }
}
