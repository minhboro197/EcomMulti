package org.example.grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import product.HelloReply;
import product.HelloRequest;
import product.HelloServiceGrpc;

@Service
public class HelloClientService {
    @GrpcClient("product-service")
    private HelloServiceGrpc.HelloServiceBlockingStub helloServiceStub;

    public String sayHello(String name) {
        HelloRequest request = HelloRequest.newBuilder().setName(name).build();
        HelloReply reply = helloServiceStub.sayHello(request);
        return reply.getMessage();
    }
}
