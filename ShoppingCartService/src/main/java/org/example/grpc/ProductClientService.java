package org.example.grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.example.BasketItem;
import org.springframework.stereotype.Service;
import product.GetProductRequest;
import product.ProductResponseGrpc;
import product.ProductServiceGrpc;

@Service
public class ProductClientService {
    @GrpcClient("product-service")
    private ProductServiceGrpc.ProductServiceBlockingStub ProductServiceStub;

    public ProductResponseGrpc getProduct(String productId ) {
        GetProductRequest request = GetProductRequest.newBuilder().setProductId(productId).build();
        return ProductServiceStub.getProduct(request);
    }
}
