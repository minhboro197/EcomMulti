package org.example.Service;

import lombok.RequiredArgsConstructor;
import org.example.BasketItem;
import org.example.DTO.BasketItemRequestDto;
import org.example.Repository.BasketItemRepository;
import org.example.Repository.ShoppingCartRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ShoppingCartService {
    private final BasketItemRepository basketItemRepository;
    private final ShoppingCartRepository shoppingCartRepository;

    //public BasketItem addBasketItem(BasketItemRequestDto basketItemRequestDto){

    //}
}
