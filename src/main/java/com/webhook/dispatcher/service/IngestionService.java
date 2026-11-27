package com.webhook.dispatcher.service;

import org.springframework.stereotype.Service;

import com.webhook.dispatcher.dto.WebhookRequest;
import com.webhook.dispatcher.entity.Event;
import com.webhook.dispatcher.entity.OutboxMessage;
import com.webhook.dispatcher.entity.OutboxStatus;
import com.webhook.dispatcher.repository.EventRepository;
import com.webhook.dispatcher.repository.OutboxMessageRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;


@Service
@Slf4j
@RequiredArgsConstructor
public class IngestionService {
    
	
    private final EventRepository eventRepository;
    private final OutboxMessageRepository outboxMessageRepository;
    private final ObjectMapper objectMapper;

	@Transactional
    public void ingest(WebhookRequest request) {
        try {
            // 1. Serialize the dynamic payload to a JSON string
            String jsonPayload = objectMapper.writeValueAsString(request.data());

            // 2. Create and save the primary Event
            Event event = Event.builder()
            		.tenantId(request.tenantId())
                    .eventType(request.eventType())
                    .payload(jsonPayload)
                    .build();
                    
            
            event = eventRepository.save(event);

            // 3. Create and save the Outbox Message in the EXACT SAME transaction
            OutboxMessage outboxMessage = OutboxMessage.builder()
                    .eventId(event.getId())
                    .tenantId(request.tenantId())
                    .status(OutboxStatus.PENDING)
                    .payload(jsonPayload) // The immutable snapshot
                    .build();
            
            outboxMessageRepository.save(outboxMessage);

            log.info("Successfully ingested event and secured in outbox. Event ID: {}", event.getId());

        } catch (JacksonException e) {
            log.error("Failed to serialize webhook payload", e);
            throw new IllegalStateException(
                    "Invalid JSON payload", e
            );
        }
    }
}