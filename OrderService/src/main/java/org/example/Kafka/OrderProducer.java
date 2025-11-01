package org.example.Kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendOrderCreated(Integer orderId) {
        kafkaTemplate.send("order-created", String.valueOf(orderId));
        System.out.println("✅ Sent message to Kafka topic 'order-created': " + orderId);
    }
}
