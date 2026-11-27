package com.webhook.dispatcher.service;

import java.util.concurrent.CompletableFuture;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.webhook.dispatcher.config.KafkaTopicConfig;
import com.webhook.dispatcher.dto.KafkaWebhookEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public CompletableFuture<Boolean> publishWebhookEvent(KafkaWebhookEvent event) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(event);
            
            // Use the tenantId as the Kafka Message Key. 
            // This guarantees all events for the same tenant go to the same partition, preserving strict chronological order.
            return kafkaTemplate.send(KafkaTopicConfig.WEBHOOK_DISPATCH_TOPIC, event.tenantId(), jsonMessage)
                    .thenApply(result -> {
                        log.debug("Successfully published event {} to partition {}", event.eventId(), result.getRecordMetadata().partition());
                        return true;
                    })
                    .exceptionally(ex -> {
                        log.error("Failed to publish event {} to Kafka", event.eventId(), ex);
                        return false;
                    });
        } catch (JacksonException e) {
            log.error("Failed to serialize Kafka event", e);
            return CompletableFuture.completedFuture(false);
        }
    }
}