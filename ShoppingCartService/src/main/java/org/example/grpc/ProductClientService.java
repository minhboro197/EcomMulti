package org.example.grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import product.GetProductRequest;
import product.ProductResponseGrpc;
import product.ProductServiceGrpc;

@Service
public class ProductClientService {
    @GrpcClient("product-service")
    private ProductServiceGrpc.ProductServiceBlockingStub ProductServiceStub;

    public String getProduct(String productId ) {
        GetProductRequest request = GetProductRequest.newBuilder().setProductId(productId).build();
        ProductResponseGrpc reply = ProductServiceStub.getProduct(request);
        return reply.toString();
    }
}
