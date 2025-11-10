package org.example.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.Service.ShoppingCartService;
import shopping_cart.BasketItemListRequestGrpc;
import shopping_cart.BasketItemListResponseGrpc;
import shopping_cart.DeleteResult;
import shopping_cart.ShoppingCartServiceGrpc;
import user.UserIdResponseGrpc;

@GrpcService
@RequiredArgsConstructor
public class ShoppingCartServerService extends ShoppingCartServiceGrpc.ShoppingCartServiceImplBase {
    private final ShoppingCartService shoppingCartService;
    @Override
    public void getBasketItem(BasketItemListRequestGrpc basketItemListRequestGrpc, StreamObserver<BasketItemListResponseGrpc> responseGrpcStreamObserver){

        BasketItemListResponseGrpc response = shoppingCartService.getSpecificBasketItem(basketItemListRequestGrpc.getEmail(), basketItemListRequestGrpc.getItemsList());
        if(response != null){
            responseGrpcStreamObserver.onNext(response);
            responseGrpcStreamObserver.onCompleted();

        }else{
            responseGrpcStreamObserver.onError(Status.NOT_FOUND
                    .withDescription("No such basket item found")
                    .asRuntimeException());
        }
    }
    @Override
    public void deleteBasketItem(BasketItemListRequestGrpc basketItemListRequestGrpc, StreamObserver<DeleteResult> responseGrpcStreamObserver){
        try{
            shoppingCartService.deleteSpecificBasketItem(basketItemListRequestGrpc.getEmail(), basketItemListRequestGrpc.getItemsList());
            DeleteResult deleteResult = DeleteResult.newBuilder()
                    .setResult("succeed")
                    .build();
            responseGrpcStreamObserver.onNext(deleteResult);
            responseGrpcStreamObserver.onCompleted();
        }catch (Exception e){
            responseGrpcStreamObserver.onError(Status.NOT_FOUND
                    .withDescription("No such basket item found")
                    .asRuntimeException());
        }
    }
}
