package com.chat.app.service;

import com.chat.app.model.ChatMessage;
import com.chat.app.repository.ChatMessageRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;

    public ChatService(ChatMessageRepository chatMessageRepository) {
        this.chatMessageRepository = chatMessageRepository;
    }

    public ChatMessage saveMessage(String sender, String content, String roomId) {
        ChatMessage message = new ChatMessage(sender, content, roomId);
        return chatMessageRepository.save(message);
    }

    public List<ChatMessage> getMessagesForRoom(String roomId) {
        return chatMessageRepository.findByRoomIdOrderByCreatedAtDesc(roomId);
    }

    public List<ChatMessage> getRecentMessages(String roomId, int limit) {
        return chatMessageRepository.findByRoomIdOrderByCreatedAtDesc(roomId)
                .stream()
                .limit(limit)
                .toList();
    }
}
