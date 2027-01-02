package com.example.notification;

import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class BudgetAlertListener {

    record BudgetExceeded(UUID eventId, Long userId, String categoryName, String month,
                          BigDecimal limitAmount, BigDecimal spent) {
    }

    private final NotificationRepository notifications;
    private final JsonMapper json;

    public BudgetAlertListener(NotificationRepository notifications, JsonMapper json) {
        this.notifications = notifications;
        this.json = json;
    }

    @KafkaListener(topics = "budget-alerts")
    public void onMessage(String payload) {
        BudgetExceeded event = json.readValue(payload, BudgetExceeded.class);
        if (event.eventId() == null || event.userId() == null || event.categoryName() == null
                || event.spent() == null || event.limitAmount() == null) {
            throw new IllegalArgumentException("Budget event is missing fields");
        }
        String message = "%s budget for %s exceeded: spent %s of %s".formatted(event.categoryName(),
                event.month(), event.spent().toPlainString(), event.limitAmount().toPlainString());
        notifications.insertIfNew(event.eventId(), event.userId(), message);
    }
}
