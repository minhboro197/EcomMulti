package org.example.Kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendOrderCreated(String orderJson) {
        kafkaTemplate.send("order-created", orderJson);
        System.out.println("✅ Sent message to Kafka topic 'order-created': " + orderJson);
    }
}
