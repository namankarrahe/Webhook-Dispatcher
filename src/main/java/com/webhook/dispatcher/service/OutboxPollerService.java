package com.webhook.dispatcher.service;

import com.webhook.dispatcher.dto.KafkaWebhookEvent;
import com.webhook.dispatcher.entity.OutboxMessage;
import com.webhook.dispatcher.entity.OutboxStatus;
import com.webhook.dispatcher.repository.OutboxMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPollerService {

    private final OutboxMessageRepository outboxMessageRepository;
    private final KafkaProducerService kafkaProducerService;

    // Run every 2 seconds. In production, this might be adjusted based on volume.
    @Scheduled(fixedDelayString = "2000")
    public void pollOutbox() {
        List<OutboxMessage> pendingMessages = outboxMessageRepository.findByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);
        
        if (pendingMessages.isEmpty()) {
            return;
        }

        log.info("Found {} pending outbox messages", pendingMessages.size());

        for (OutboxMessage message : pendingMessages) {
            KafkaWebhookEvent kafkaEvent = new KafkaWebhookEvent(
                    message.getId(),
                    message.getEventId(),
                    message.getTenantId(),
                    message.getPayload()
            );

            kafkaProducerService.publishWebhookEvent(kafkaEvent)
                    .thenAccept(success -> {
                        if (success) {
                            // If Kafka confirms receipt, update the database status
                            message.setStatus(OutboxStatus.PUBLISHED);
                            outboxMessageRepository.save(message);
                            log.debug("Marked outbox message {} as PUBLISHED", message.getId());
                        }
                    });
        }
    }
}