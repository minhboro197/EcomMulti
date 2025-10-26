package org.example.Kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendPaymentCreated(String orderJson) {
        kafkaTemplate.send("payment-processed", orderJson);
        System.out.println("✅ Sent message to Kafka topic 'payment-process': " + orderJson);
    }
}
