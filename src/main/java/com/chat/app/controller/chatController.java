package com.chat.app.controller;

import com.chat.app.model.ChatMessage;
import com.chat.app.service.ChatService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import com.fasterxml.jackson.databind.ObjectMapper;

@Controller
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(ChatMessage message) {
        try {
            // Validate message
            if (message == null || message.getSender() == null) {
                System.err.println("❌ Invalid message received");
                return null;
            }
            
            // Set default room if not provided
            if (message.getRoomId() == null) {
                message.setRoomId("general");
            }
            
            // Save to database
            ChatMessage savedMessage = chatService.saveMessage(
                message.getSender(),
                message.getContent(),
                message.getRoomId()
            );
            
            System.out.println("✅ Message saved: " + message.getSender() + " - " + message.getContent());
            return savedMessage;
            
        } catch (Exception e) {
            System.err.println("❌ Error saving message: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
