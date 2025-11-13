package com.chat.app.controller;

import com.chat.app.model.ChatMessage;
import com.chat.app.service.ChatService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ChatController {
    
    private final ChatService chatService;
    
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }
    
    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(ChatMessage message) {
        ChatMessage savedMessage = chatService.saveMessage(
            message.getSender(),
            message.getContent(),
            message.getRoomId()
        );
        return savedMessage;
    }
}

@RestController
@RequestMapping("/api/chat")
class ChatHistoryController {
    
    private final ChatService chatService;
    
    public ChatHistoryController(ChatService chatService) {
        this.chatService = chatService;
    }
    
    @GetMapping("/history/{roomId}")
    public List<ChatMessage> getChatHistory(@PathVariable String roomId) {
        return chatService.getMessagesForRoom(roomId);
    }
    
    @GetMapping("/recent/{roomId}")
    public List<ChatMessage> getRecentMessages(
            @PathVariable String roomId,
            @RequestParam(defaultValue = "50") int limit) {
        return chatService.getRecentMessages(roomId, limit);
    }
}



