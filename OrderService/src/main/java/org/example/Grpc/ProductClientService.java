package org.example.Grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import product.*;


@Service
public class ProductClientService {
    @GrpcClient("product-service")
    private ProductServiceGrpc.ProductServiceBlockingStub ProductServiceStub;

    public ProductResponseGrpc getProduct(String productId ) {
        GetProductRequest request = GetProductRequest.newBuilder().setProductId(productId).build();
        return ProductServiceStub.getProduct(request);
    }

    public ReduceStockResponseGrpc reduceStock(ListReduceStockRequestGrpc listReduceStockRequestGrpc){
        return ProductServiceStub.reduceStock(listReduceStockRequestGrpc);
    }
}
