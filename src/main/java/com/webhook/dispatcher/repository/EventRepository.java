package com.webhook.dispatcher.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.webhook.dispatcher.entity.Event;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {

}
