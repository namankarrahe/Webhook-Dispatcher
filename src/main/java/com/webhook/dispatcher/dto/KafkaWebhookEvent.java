package com.webhook.dispatcher.dto;

import java.util.UUID;

public record KafkaWebhookEvent(
        UUID outboxMessageId,
        UUID eventId,
        String tenantId,
        String payload
) {}