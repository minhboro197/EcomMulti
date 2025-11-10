package org.example.DTO;

import org.example.BasketItem;
import org.springframework.stereotype.Component;
import product.ProductResponseGrpc;
import shopping_cart.BasketItemListRequestGrpc;
import shopping_cart.BasketItemListResponseGrpc;
import shopping_cart.BasketItemResponseGrpc;

import java.math.BigDecimal;
import java.util.List;

@Component
public class Mapper {
    public BasketItem productGrpcToBasketEntity(ProductResponseGrpc grpcResponse, Integer quantity) {
        if (grpcResponse == null) {
            return null;
        }

        BasketItem basketItem = new BasketItem();
        basketItem.setProductId(Integer.valueOf(grpcResponse.getId()));
        basketItem.setName(grpcResponse.getName());
        basketItem.setQuantity(quantity);
        if(grpcResponse.getFlashSaleActive()){
            basketItem.setPrice(BigDecimal.valueOf(grpcResponse.getFlashSalePrice()));
        }else{
            basketItem.setPrice(BigDecimal.valueOf(grpcResponse.getPrice()));
        }
        basketItem.setImageUrl(grpcResponse.getVariantImagesList().get(0).getImageUrl());
        return basketItem;
    }

    public BasketItemResponseDto basketItemToBasketItemResponseDto(BasketItem basketItem){
        if (basketItem == null) {
            return null;
        }
        BasketItemResponseDto basketItemResponseDto = new BasketItemResponseDto();
        basketItemResponseDto.setId(basketItem.getId());
        basketItemResponseDto.setProductId(basketItem.getProductId());
        basketItemResponseDto.setName(basketItem.getName());
        basketItemResponseDto.setQuantity(basketItem.getQuantity());
        basketItemResponseDto.setPrice(basketItem.getPrice());
        basketItemResponseDto.setImageUrl(String.valueOf(basketItem.getImageUrl()));
        return basketItemResponseDto;
    }

    public BasketItemListResponseGrpc toBasketItemResponseListGrpc(List<BasketItem> basketItems){
        BasketItemListResponseGrpc.Builder listBuilder = BasketItemListResponseGrpc.newBuilder();

        for (BasketItem basketItem : basketItems) {
            BasketItemResponseGrpc basketItemResponseGrpc = BasketItemResponseGrpc.newBuilder()
                    .setId(basketItem.getId())
                    .setProductId(basketItem.getProductId())
                    .setName(basketItem.getName())
                    //.setVariantName(basketItem.getVariantName())
                    .setImageUrl(basketItem.getImageUrl())
                    .setQuantity(basketItem.getQuantity())
                    .setPrice(basketItem.getPrice().doubleValue()) // simpler
                    .build();

            listBuilder.addItems(basketItemResponseGrpc);
        }
        return listBuilder.build();
    }
}
