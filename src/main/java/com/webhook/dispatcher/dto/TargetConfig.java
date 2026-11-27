package com.webhook.dispatcher.dto;

public record TargetConfig(
        String targetUrl,
        String secretKey
) {}