package com.webhook.dispatcher.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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

@Table(name="events")
@Entity
@Getter
@Setter
@AllArgsConstructor 
@NoArgsConstructor
@Builder
public class Event {
	
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;
	
	@Column(name="tenant_id", nullable= false)
	private String tenantId;
	
	
	@Column(name="event_type", nullable= false )
	private String eventType;
	
	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name="payload", columnDefinition="jsonb", nullable=false)
	private String payload;
	
	@CreationTimestamp
	@Column(name="created_at", updatable=false)
	private Instant createdAt;

	
	
	

}
