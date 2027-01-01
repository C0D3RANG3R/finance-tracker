package com.example.finance.outbox;

import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
public class Outbox {

    private final OutboxRepository repository;
    private final JsonMapper json;

    public Outbox(OutboxRepository repository, JsonMapper json) {
        this.repository = repository;
        this.json = json;
    }

    // MANDATORY: fails if called without the business transaction
    @Transactional(propagation = Propagation.MANDATORY)
    public void add(UUID eventId, String topic, String key, Object payload) {
        repository.save(new OutboxEvent(eventId, topic, key, json.writeValueAsString(payload)));
    }
}
