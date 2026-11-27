package com.webhook.dispatcher.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.webhook.dispatcher.entity.WebhookEndpoint;

@Repository
public interface WebhookEndpointRepository extends JpaRepository<WebhookEndpoint, UUID> {

	Optional<WebhookEndpoint> findByTenantId(String tenantId);
	
}
