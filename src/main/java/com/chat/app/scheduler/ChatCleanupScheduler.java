package com.chat.app.scheduler;

import com.chat.app.repository.ChatMessageRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class ChatCleanupScheduler {

    private final ChatMessageRepository chatMessageRepository;

    public ChatCleanupScheduler(ChatMessageRepository chatMessageRepository) {
        this.chatMessageRepository = chatMessageRepository;
    }

    @Scheduled(fixedRate = 3600000)
    public void deleteOldMessages() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
        chatMessageRepository.deleteByCreatedAtBefore(cutoff);
        System.out.println("✅ Deleted messages older than 24 hours at: " + LocalDateTime.now());
    }
}
