package com.chat.app.controller;

import com.chat.app.model.ChatMessage;
import com.chat.app.service.ChatService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatHistoryController1 {

    private final ChatService chatService;

    public ChatHistoryController1(ChatService chatService) {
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
