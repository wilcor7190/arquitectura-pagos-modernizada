package com.banca.payments.domain.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Base interface for all domain events.
 * Domain layer — no Spring/JPA dependencies.
 */
public interface DomainEvent {

    UUID getEventId();

    String getEventType();

    String getEventVersion();

    Instant getOccurredAt();

    UUID getAggregateId();
}
