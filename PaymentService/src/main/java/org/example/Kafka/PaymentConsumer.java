package org.example.Kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentConsumer {

    @KafkaListener(topics = "order-created", groupId = "payment-group")
    public void consume(String message) {
        System.out.println("� Received order message in payment-group: " + message);
        // process payment logic here...
    }
}
