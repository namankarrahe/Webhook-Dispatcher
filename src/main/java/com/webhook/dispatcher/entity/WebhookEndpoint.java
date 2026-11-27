package com.webhook.dispatcher.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "webhook_endpoints")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebhookEndpoint {
	
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;
	
	@Column(name="tenant_Id", nullable=false, unique= true)
	private String tenantId;
	
	@Column(name="tenant_url", nullable = false)
	private String tenantUrl;
	
	@Column(name="secret_key", nullable = false)
	private String secretKey;
	
	@Column(name="rate_limit_per_second", nullable= false )
	private Integer rateLimitPerSecond;
	
	@CreationTimestamp
	@Column(name="created_at", updatable=false)
	private Instant createdAt;
	
	
	
}
