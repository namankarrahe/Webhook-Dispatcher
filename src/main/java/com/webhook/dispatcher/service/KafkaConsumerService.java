package com.webhook.dispatcher.service;


import com.webhook.dispatcher.config.KafkaTopicConfig;
import com.webhook.dispatcher.dto.KafkaWebhookEvent;
import com.webhook.dispatcher.entity.WebhookEndpoint;
import com.webhook.dispatcher.repository.WebhookEndpointRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

import org.springframework.http.MediaType;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final ObjectMapper objectMapper;
    private final RestClient webhookRestClient;
    private final WebhookEndpointRepository endpointRepository;
    private final RedisService redisService; // Inject the new Redis Service

    @KafkaListener(topics = KafkaTopicConfig.WEBHOOK_DISPATCH_TOPIC, groupId = "webhook-group")
    public void consumeWebhookEvent(String jsonMessage) {
        try {
            KafkaWebhookEvent event = objectMapper.readValue(jsonMessage, KafkaWebhookEvent.class);
            
            // 1. Idempotency Check (The Ghost Failure Defense)
            if (redisService.isDuplicate(event.eventId().toString())) {
                log.warn("Duplicate webhook detected. Skipping dispatch for event {}", event.eventId());
                return; // Safely ignore the duplicate
            }

            Optional<WebhookEndpoint> configOpt = endpointRepository.findByTenantId(event.tenantId());
            if (configOpt.isEmpty()) {
                log.error("No routing configuration found for tenant {}", event.tenantId());
                return;
            }
            
            WebhookEndpoint config = configOpt.get();

           
            if (redisService.isRateLimited(event.tenantId(), config.getRateLimitPerSecond())) {
                log.warn("Rate limit exceeded for tenant {}. Re-queueing event {}", event.tenantId(), event.eventId());
                return; 
            }

            log.debug("Dispatching webhook to {}", config.getTenantUrl());
            
            webhookRestClient.post()
                    .uri(config.getTenantUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Idempotency-Key", event.eventId().toString())
                    .body(event.payload())
                    .retrieve()
                    .toBodilessEntity();

            log.info("Successfully dispatched webhook {} to tenant {}", event.eventId(), event.tenantId());

        } catch (Exception e) {
            log.error("Failed to process or dispatch webhook from Kafka", e);
        }
    }
}