package org.example.Grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import order.*;
import org.springframework.stereotype.Service;

@Service
public class OrderClientService {
    @GrpcClient("order-service")
    private OrderServiceGrpc.OrderServiceBlockingStub orderServiceBlockingStub;

    public GetPaymentRefResponseGrpc setOrderPaymentRef(String orderId, String paymentRef ) {
        SetPaymentRefRequestGrpc request = SetPaymentRefRequestGrpc.newBuilder().setOrderId(orderId).setPaymentRef(paymentRef).build();
        return orderServiceBlockingStub.setOrderPaymentRef(request);
    }

    public GetPaymentCompleteResponseGrpc setOrderTransactionNo(String paymentRef, String transactionNo){
        SetPaymentCompleteGrpc request = SetPaymentCompleteGrpc.newBuilder().setPaymentRef(paymentRef).setTransactionCode(transactionNo).build();
        return orderServiceBlockingStub.setOrderPaymentComplete(request);
    }
}
