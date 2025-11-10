package org.example.Grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import shopping_cart.*;

import java.util.List;

@Service
public class ShoppingCartClientService {
    @GrpcClient("shoppingcart-service")
    private ShoppingCartServiceGrpc.ShoppingCartServiceBlockingStub shoppingCartServiceBlockingStub;
    public BasketItemListResponseGrpc getShoppingCartItem(String email, List<Integer> productIds){
        BasketItemListRequestGrpc.Builder basketItemListRequestGrpc = BasketItemListRequestGrpc.newBuilder().setEmail(email);
        for(Integer productId: productIds){
            BasketItemRequestGrpc basketItemRequestGrpc = BasketItemRequestGrpc.newBuilder().setProductId(productId).build();
            basketItemListRequestGrpc.addItems(basketItemRequestGrpc);
        }
        BasketItemListRequestGrpc request = basketItemListRequestGrpc.build();

        return shoppingCartServiceBlockingStub.getBasketItem(request);
    }

    public DeleteResult deleteShoppingCartItem(String email, List<Integer> productIds){
        BasketItemListRequestGrpc.Builder basketItemListRequestGrpc = BasketItemListRequestGrpc.newBuilder().setEmail(email);
        for(Integer productId: productIds){
            BasketItemRequestGrpc basketItemRequestGrpc = BasketItemRequestGrpc.newBuilder().setProductId(productId).build();
            basketItemListRequestGrpc.addItems(basketItemRequestGrpc);
        }
        BasketItemListRequestGrpc request = basketItemListRequestGrpc.build();

        return shoppingCartServiceBlockingStub.deleteBasketItem(request);
    }
}
