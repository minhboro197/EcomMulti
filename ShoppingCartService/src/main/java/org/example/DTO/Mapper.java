package org.example.DTO;

import org.example.BasketItem;
import org.springframework.stereotype.Component;
import product.ProductResponseGrpc;

import java.math.BigDecimal;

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
        basketItem.setPrice(BigDecimal.valueOf(grpcResponse.getPrice()));
        basketItem.setImageUrl(String.valueOf(grpcResponse.getVariantImagesList().get(0)));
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
}
