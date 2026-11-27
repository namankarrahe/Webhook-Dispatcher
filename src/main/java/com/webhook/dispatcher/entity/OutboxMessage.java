package com.webhook.dispatcher.entity;

import java.time.Instant;

import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Table(name="outbox_messages")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OutboxMessage {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;
	
	@Column(name="event_id",nullable=false)
	private UUID eventId;
	
	@Column(name="tenant_id",nullable = false)
	private String tenantId;
	
	@Enumerated(EnumType.STRING)
	@Column(name="status", nullable=false)
	private OutboxStatus status;
	
	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name="payload",columnDefinition="jsonb",nullable=false)
	private String payload;
	
	@CreationTimestamp
	@Column(name="created_at", updatable=false)
	private Instant createdAt;
	
	
	
}
