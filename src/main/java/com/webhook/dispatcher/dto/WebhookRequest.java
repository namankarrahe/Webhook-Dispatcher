package com.webhook.dispatcher.dto;

import java.util.Map;

public record WebhookRequest(
		
		String tenantId,
		String eventType,
		Map<String, Object> data
		
		
		)

{

}
