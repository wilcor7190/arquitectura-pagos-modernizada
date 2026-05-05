package com.banca.payments.config;

import com.banca.payments.adapter.out.persistence.repository.OutboxJpaRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;

import jakarta.annotation.PostConstruct;

/**
 * Observability configuration: registers custom Micrometer gauges.
 */
@Configuration
public class ObservabilityConfig {

    private final MeterRegistry meterRegistry;
    private final OutboxJpaRepository outboxRepository;

    public ObservabilityConfig(MeterRegistry meterRegistry, OutboxJpaRepository outboxRepository) {
        this.meterRegistry = meterRegistry;
        this.outboxRepository = outboxRepository;
    }

    @PostConstruct
    public void registerGauges() {
        Gauge.builder("payments.outbox.pending.count", outboxRepository,
            repo -> repo.findPendingEvents(PageRequest.of(0, Integer.MAX_VALUE)).size())
            .description("Number of pending outbox events waiting to be published to Kafka")
            .register(meterRegistry);
    }
}
