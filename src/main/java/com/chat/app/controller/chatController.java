package com.chat.app.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import com.chat.app.model.ChatMessage;

@Controller
public class chatController {

    @MessageMapping("/sendMessage")
    @SendTo("/topic/messages")
    public ChatMessage sendMessage(ChatMessage message) {
        System.out.println("=================================");
        System.out.println("📨 MESSAGE RECEIVED IN BACKEND!");
        System.out.println("Sender: " + message.getSender());
        System.out.println("Content: " + message.getContent());
        System.out.println("=================================");
        return message;
    }

    @GetMapping("/chat")
    public String chat() {
        return "chat";
    }
}
