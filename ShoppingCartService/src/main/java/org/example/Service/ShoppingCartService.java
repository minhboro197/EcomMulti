package org.example.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.BasketItem;
import org.example.DTO.BasketItemRequestDto;
import org.example.DTO.BasketItemResponseDto;
import org.example.DTO.Mapper;
import org.example.Repository.BasketItemRepository;
import org.example.Repository.ShoppingCartRepository;
import org.example.ShoppingCart;
import org.example.grpc.ProductClientService;
import org.example.grpc.UserClientService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import product.ProductResponseGrpc;
import shopping_cart.BasketItemListResponseGrpc;
import shopping_cart.BasketItemRequestGrpc;
import shopping_cart.DeleteResult;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ShoppingCartService {
    private final BasketItemRepository basketItemRepository;
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductClientService productClientService;
    private final UserClientService userClientService;
    private final Mapper mapper;

    public BasketItemListResponseGrpc getSpecificBasketItem(String email, List<BasketItemRequestGrpc> basketItemRequestGrpc){
        Integer userId = userClientService.getUserId(email);
        ShoppingCart shoppingCart =  shoppingCartRepository.findByUserId(userId).orElseThrow(()->new EntityNotFoundException("No shopping cart"));
        List<Integer> productIds = basketItemRequestGrpc.stream()
                .map(BasketItemRequestGrpc::getProductId)
                .toList();
        return mapper.toBasketItemResponseListGrpc(basketItemRepository.findAllByShoppingCartIdAndProductIdIn(shoppingCart.getId(),productIds));
    }

    public void deleteSpecificBasketItem(String email, List<BasketItemRequestGrpc> basketItemRequestGrpc){
        Integer userId = userClientService.getUserId(email);
        ShoppingCart shoppingCart =  shoppingCartRepository.findByUserId(userId).orElseThrow(()->new EntityNotFoundException("No shopping cart"));
        List<Integer> productIds = basketItemRequestGrpc.stream()
                .map(BasketItemRequestGrpc::getProductId)
                .toList();
        basketItemRepository.deleteAllByShoppingCartIdAndProductIdIn(shoppingCart.getId(),productIds);
    }

    public ShoppingCart createUserShoppingCart(String email){
        Integer userId = userClientService.getUserId(email);
        ShoppingCart shoppingCart =  shoppingCartRepository.findByUserId(userId).orElse(null);
        if(shoppingCart == null ){
            ShoppingCart shoppingCart1 = new ShoppingCart();
            shoppingCart1.setUserId(userId);
            return shoppingCartRepository.save(shoppingCart1);
        }
        return shoppingCart;
    }

    public BasketItemResponseDto addBasketItem(BasketItemRequestDto basketItemRequestDto){
        Integer userId = userClientService.getUserId(basketItemRequestDto.getEmail());
        ShoppingCart shoppingCart =  shoppingCartRepository.findByUserId(userId).orElse(null);
        BasketItem existingBasketItem = basketItemRepository.findByProductId(basketItemRequestDto.getProductId()).orElse(null);
        if (existingBasketItem == null){
            ProductResponseGrpc productResponseGrpc =  productClientService.getProduct(String.valueOf(basketItemRequestDto.getProductId()));
            BasketItem basketItem = mapper.productGrpcToBasketEntity(productResponseGrpc, basketItemRequestDto.getQuantity());
            basketItem.setShoppingCart(shoppingCart);
            BasketItem savedBasketItem = basketItemRepository.save(basketItem);
            return mapper.basketItemToBasketItemResponseDto(savedBasketItem);
        }
        if (basketItemRequestDto.getOperation().equals("add")){
            existingBasketItem.setQuantity(existingBasketItem.getQuantity()+basketItemRequestDto.getQuantity());
        }else if(basketItemRequestDto.getOperation().equals("minus")){
            if(existingBasketItem.getQuantity() > 1) {
                existingBasketItem.setQuantity(existingBasketItem.getQuantity() - basketItemRequestDto.getQuantity());
            }
        }
        BasketItem savedBasketItem = basketItemRepository.save(existingBasketItem);
        return mapper.basketItemToBasketItemResponseDto(savedBasketItem);
    }

    public void deleteBasketItem(BasketItemRequestDto basketItemRequestDto){
        Integer userId = userClientService.getUserId(basketItemRequestDto.getEmail());
        ShoppingCart shoppingCart =  shoppingCartRepository.findByUserId(userId).orElseThrow(() -> new EntityNotFoundException("Cart not found for userId " + userId));;
        BasketItem existingBasketItem = basketItemRepository.findByShoppingCartIdAndProductId(shoppingCart.getId(), basketItemRequestDto.getProductId()).orElseThrow(()->new EntityNotFoundException("No such item to delete"));
        System.out.println(existingBasketItem.getId());
        basketItemRepository.delete(existingBasketItem);
    }

}
