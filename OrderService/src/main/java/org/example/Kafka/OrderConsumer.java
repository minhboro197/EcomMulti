package org.example.Kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderConsumer {
    @KafkaListener(topics = "payment-processed", groupId = "order-group")
    public void consume(String message) {
        System.out.println("� Received payment process message in order-group: " + message);
        // process payment logic here...
    }
}
