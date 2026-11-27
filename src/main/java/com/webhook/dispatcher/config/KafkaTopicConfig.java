package com.webhook.dispatcher.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String WEBHOOK_DISPATCH_TOPIC = "webhook-dispatch-events";

    @Bean
    public NewTopic webhookDispatchTopic() {
        return TopicBuilder.name(WEBHOOK_DISPATCH_TOPIC)
                .partitions(3) // 3 partitions allow up to 3 consumer threads to read in parallel
                .replicas(1)
                .build();
    }
}