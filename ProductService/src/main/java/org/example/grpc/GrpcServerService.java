package org.example.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.ProductImage;

import org.example.ProductVariant;
import org.example.Repository.ProductVariantRepository;

import org.example.Service.ProductService;
import org.springframework.transaction.annotation.Transactional;
import product.*;

import java.util.stream.Collectors;


@GrpcService
@RequiredArgsConstructor
public class GrpcServerService extends ProductServiceGrpc.ProductServiceImplBase {
    private final ProductVariantRepository variantRepository;
    private final ProductService productService;
    @Override
    @Transactional(readOnly = true)
    public void getProduct(GetProductRequest request, StreamObserver<ProductResponseGrpc> responseStreamObserver){
        Integer productId = Integer.valueOf(request.getProductId());
        ProductVariant productVariant = variantRepository.findById(productId).orElseThrow(()-> new EntityNotFoundException("Not found product"));

        // 1. Convert the list of ProductImageEntity objects into a list of ProductImage messages.
        var imageMessages = productVariant.getProductImageList().stream()
                .map(GrpcServerService::toProductImage)
                .collect(Collectors.toList());


        ProductResponseGrpc productResponse = ProductResponseGrpc.newBuilder().setId(String.valueOf(productVariant.getId()))
                .setName(productVariant.getName())
                .setDescription(productVariant.getDescription())
                .setPrice(Double.parseDouble(String.valueOf(productVariant.getPrice())))
                .setStockQuantity(productVariant.getStockQuantity())
                .setFlashSaleActive(productVariant.getFlashSaleActive())
                .setFlashSalePrice(Double.parseDouble(String.valueOf(productVariant.getFlashPrice())))
                .addAllVariantImages(imageMessages).build();
        if(productVariant != null){
            responseStreamObserver.onNext(productResponse);
            responseStreamObserver.onCompleted();
        }else{
            responseStreamObserver.onError(Status.NOT_FOUND
                    .withDescription("Product with ID " + productId + " not found.")
                    .asRuntimeException());
        }

    }
    private static ProductImageGrpc toProductImage(ProductImage imageEntity) {
        return ProductImageGrpc.newBuilder()
                .setId(String.valueOf(imageEntity.getId()))
                .setIsPrimary(imageEntity.getIsPrimary())
                .setImageUrl(imageEntity.getImageUrl())
                .build();
    }

    @Override
    public void reduceStock(ListReduceStockRequestGrpc listReduceStockRequestGrpc,  StreamObserver<ReduceStockResponseGrpc> responseStreamObserver){
        try{
            productService.safeReduceStock(listReduceStockRequestGrpc);
        } catch (Exception e) {
            ReduceStockResponseGrpc responseGrpc = ReduceStockResponseGrpc.newBuilder().setResult("failed").build();
            responseStreamObserver.onNext(responseGrpc);
            responseStreamObserver.onCompleted();
            responseStreamObserver.onError(Status.INTERNAL
                    .withDescription("Product out of stock")
                    .asRuntimeException());
        }
        ReduceStockResponseGrpc responseGrpc = ReduceStockResponseGrpc.newBuilder().setResult("succeed").build();
        responseStreamObserver.onNext(responseGrpc);
        responseStreamObserver.onCompleted();
    }



}
