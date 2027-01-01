package com.example.finance.outbox;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private UUID eventId;
    private String topic;
    private String eventKey;
    private String payload;
    private Instant createdAt = Instant.now();
    private Instant publishedAt;

    protected OutboxEvent() {
    }

    public OutboxEvent(UUID eventId, String topic, String eventKey, String payload) {
        this.eventId = eventId;
        this.topic = topic;
        this.eventKey = eventKey;
        this.payload = payload;
    }

    void markPublished() {
        this.publishedAt = Instant.now();
    }

    String getTopic() {
        return topic;
    }

    String getEventKey() {
        return eventKey;
    }

    String getPayload() {
        return payload;
    }

    Instant getPublishedAt() {
        return publishedAt;
    }
}
