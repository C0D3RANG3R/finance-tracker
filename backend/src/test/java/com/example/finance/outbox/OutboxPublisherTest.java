package com.example.finance.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

class OutboxPublisherTest {

    private final OutboxRepository repository = mock(OutboxRepository.class);
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);

    @Test
    void keepsTheEventWhenKafkaFails() {
        OutboxEvent event = new OutboxEvent(UUID.randomUUID(), "t", "1", "{}");
        when(repository.lockNextBatch()).thenReturn(List.of(event));
        when(kafka.send("t", "1", "{}"))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("down")));

        new OutboxPublisher(repository, kafka).publishPending();

        assertThat(event.getPublishedAt()).isNull();
    }
}
