package com.webhook.dispatcher.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final StringRedisTemplate redisTemplate;
    
    private static final String IDEMPOTENCY_PREFIX = "idempotency:";
    private static final String RATE_LIMIT_PREFIX = "ratelimit:";

   
    public boolean isDuplicate(String eventId) {
        String key = IDEMPOTENCY_PREFIX + eventId;
        
        Boolean isNew = redisTemplate.opsForValue().setIfAbsent(key, "PROCESSED", Duration.ofHours(24));
        return Boolean.FALSE.equals(isNew); // Return true if it's a duplicate
    }

   
    public boolean isRateLimited(String tenantId, int maxRequestsPerSecond) {
        String key = RATE_LIMIT_PREFIX + tenantId + ":" + System.currentTimeMillis() / 1000;
        
        Long currentCount = redisTemplate.opsForValue().increment(key);
        
        if (currentCount != null && currentCount == 1) {
            // First request in this second, set the key to expire in 2 seconds to clean up RAM
            redisTemplate.expire(key, Duration.ofSeconds(2));
        }
        
        return currentCount != null && currentCount > maxRequestsPerSecond;
    }
}