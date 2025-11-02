package org.example.Grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import order.*;
import org.example.Service.OrderService;

@GrpcService
@RequiredArgsConstructor
public class OrderServerService extends OrderServiceGrpc.OrderServiceImplBase {
    private final OrderService orderService;
    @Override
    public void setOrderPaymentRef(SetPaymentRefRequestGrpc setPaymentRefRequestGrpc, StreamObserver<GetPaymentRefResponseGrpc> responseGrpcStreamObserver){
        GetPaymentRefResponseGrpc getPaymentRefResponseGrpc =  orderService.setPaymentReference(Integer.valueOf(setPaymentRefRequestGrpc.getOrderId()), setPaymentRefRequestGrpc.getPaymentRef());
        if(getPaymentRefResponseGrpc != null){
            responseGrpcStreamObserver.onNext(getPaymentRefResponseGrpc);
            responseGrpcStreamObserver.onCompleted();

        }else{
            responseGrpcStreamObserver.onError(Status.NOT_FOUND
                    .withDescription("No such order")
                    .asRuntimeException());
        }
    }

    @Override
    public void setOrderPaymentComplete(SetPaymentCompleteGrpc setPaymentCompleteGrpc, StreamObserver<GetPaymentCompleteResponseGrpc> responseGrpcStreamObserver){
        GetPaymentCompleteResponseGrpc getPaymentCompleteResponseGrpc = orderService.setPaymentComplete(setPaymentCompleteGrpc.getPaymentRef(),setPaymentCompleteGrpc.getTransactionCode());
        if(getPaymentCompleteResponseGrpc != null){
            responseGrpcStreamObserver.onNext(getPaymentCompleteResponseGrpc);
            responseGrpcStreamObserver.onCompleted();

        }else{
            responseGrpcStreamObserver.onError(Status.NOT_FOUND
                    .withDescription("No such order")
                    .asRuntimeException());
        }
    }
}