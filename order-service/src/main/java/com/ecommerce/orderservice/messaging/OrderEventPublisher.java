package com.ecommerce.orderservice.messaging;

import com.ecommerce.common.config.KafkaTopicConfig;
import com.ecommerce.common.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publisher for order events to Kafka
 * Demonstrates ASYNCHRONOUS communication
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publish OrderCreatedEvent to Kafka
     * This is ASYNCHRONOUS - fire and forget
     */
    public void publishOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Publishing OrderCreatedEvent for order {} to Kafka topic {}",
                event.getOrderId(), KafkaTopicConfig.ORDER_EVENTS_TOPIC);

        kafkaTemplate.send(KafkaTopicConfig.ORDER_EVENTS_TOPIC,
                event.getOrderId().toString(),
                event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("OrderCreatedEvent published successfully for order {}", event.getOrderId());
                    } else {
                        log.error("Failed to publish OrderCreatedEvent for order {}: {}",
                                event.getOrderId(), ex.getMessage());
                    }
                });
    }
}
