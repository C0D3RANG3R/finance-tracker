package com.example.notification;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.core.JacksonException;

@Configuration
public class KafkaErrorConfig {

    static final String DEAD_LETTERS = "budget-alerts.dlt";

    @Bean
    NewTopic deadLetterTopic() {
        return TopicBuilder.name(DEAD_LETTERS).partitions(1).replicas(1).build();
    }

    // 1 attempt + 3 retries, then the message is parked so others can continue
    @Bean
    DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> kafka) {
        var recoverer = new DeadLetterPublishingRecoverer(kafka,
                (record, error) -> new TopicPartition(DEAD_LETTERS, 0));
        var handler = new DefaultErrorHandler(recoverer, new FixedBackOff(1000, 3));
        // Bad data never gets better, so don't retry it
        handler.addNotRetryableExceptions(JacksonException.class, IllegalArgumentException.class);
        return handler;
    }
}
