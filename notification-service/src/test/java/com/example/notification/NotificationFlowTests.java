package com.example.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.kafka.KafkaContainer;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
class NotificationFlowTests {

    @Autowired KafkaTemplate<Object, Object> kafka;
    @Autowired KafkaContainer broker;
    @Autowired NotificationRepository notifications;
    @Autowired MockMvc mockMvc;
    @Autowired KafkaAdmin admin;

    @Test
    void createsTheAlertTopicWithThreePartitions() {
        assertThat(admin.describeTopics("budget-alerts").get("budget-alerts").partitions())
                .hasSize(3);
    }

    @Test
    void storesADuplicateEventOnceAndKeepsItPrivate() throws Exception {
        String event = """
                {"eventId":"%s","userId":7,"categoryName":"Food","month":"2027-01",
                 "limitAmount":500,"spent":600}""".formatted(UUID.randomUUID());
        kafka.send("budget-alerts", "7", event);
        kafka.send("budget-alerts", "7", event);
        // Same key, so this arrives after both copies above
        kafka.send("budget-alerts", "7", event.replaceFirst("\"eventId\":\"[^\"]+\"",
                "\"eventId\":\"" + UUID.randomUUID() + "\""));

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(notifications.findTop50ByUserIdOrderByIdDesc(7L)).hasSize(2));

        Long id = notifications.findTop50ByUserIdOrderByIdDesc(7L).getFirst().getId();
        mockMvc.perform(patch("/api/v1/notifications/" + id + "/read")
                        .with(jwt().jwt(t -> t.subject("8"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void movesAnUnreadableMessageToTheDeadLetterTopic() {
        kafka.send("budget-alerts", "9", "not json");

        Map<String, Object> config = Map.of("bootstrap.servers", broker.getBootstrapServers(),
                "group.id", "dlt-test", "auto.offset.reset", "earliest");
        try (var consumer = new KafkaConsumer<>(config, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of(KafkaErrorConfig.DEAD_LETTERS));
            await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                    assertThat(consumer.poll(Duration.ofSeconds(1))).isNotEmpty());
        }
    }
}
