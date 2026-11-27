package com.webhook.dispatcher.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.webhook.dispatcher.entity.OutboxMessage;
import com.webhook.dispatcher.entity.OutboxStatus;

@Repository
public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, UUID> {
	
	List<OutboxMessage> findByStatusOrderByCreatedAtAsc(OutboxStatus status);

}
