package com.webhook.dispatcher.controller;

import com.webhook.dispatcher.dto.WebhookRequest;
import com.webhook.dispatcher.service.IngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
public class IngestionController {

    private final IngestionService ingestionService;

    @PostMapping("/ingest")
    public ResponseEntity<String> ingestWebhook(@RequestBody WebhookRequest request) {
        ingestionService.ingest(request);
        return ResponseEntity.accepted().body("Webhook trigger accepted and queued for dispatch.");
    }
}