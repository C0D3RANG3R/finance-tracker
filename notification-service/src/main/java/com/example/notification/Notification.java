package com.example.notification;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

// Rows are inserted by the repository's native query, so there are no setters
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    private Long id;
    private UUID eventId;
    private Long userId;
    private String message;
    private Instant createdAt;
    private Instant readAt;

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getReadAt() {
        return readAt;
    }
}
