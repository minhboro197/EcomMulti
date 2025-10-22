package org.example.grpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.Service.ShoppingCartService;
import shopping_cart.BasketItemListRequestGrpc;
import shopping_cart.BasketItemListResponseGrpc;
import shopping_cart.DeleteResult;
import shopping_cart.ShoppingCartServiceGrpc;
import user.UserIdResponseGrpc;

@GrpcService
public class ShoppingCartServerService extends ShoppingCartServiceGrpc.ShoppingCartServiceImplBase {
    @Override
    public void getBasketItem(BasketItemListRequestGrpc basketItemListRequestGrpc, StreamObserver<BasketItemListResponseGrpc> responseGrpcStreamObserver){
        System.out.println("asdfsaf");
        basketItemListRequestGrpc.getItemsList();
    }
    @Override
    public void deleteBasketItem(BasketItemListRequestGrpc basketItemListRequestGrpc, StreamObserver<DeleteResult> responseGrpcStreamObserver){
        System.out.println("asdfsaf");
    }
}
