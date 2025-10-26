package org.example.Kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ProductConsumer {

    @KafkaListener(topics = "payment-processed", groupId = "product-group")
    public void consume(String message) {
        System.out.println("Received payment message in product-group: " + message);
        // process payment logic here...
    }
}
