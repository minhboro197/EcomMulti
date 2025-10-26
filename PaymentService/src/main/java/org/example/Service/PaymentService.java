package org.example.Service;

import lombok.RequiredArgsConstructor;
import org.example.Kafka.PaymentProducer;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentProducer paymentProducer;

    public void sendPaymentCreated(String json){
        paymentProducer.sendPaymentCreated(json);
    }
}
