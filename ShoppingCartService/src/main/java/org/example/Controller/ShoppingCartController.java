package org.example.Controller;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.example.DTO.BasketItemRequestDto;
import org.example.DTO.BasketItemResponseDto;
import org.example.DTO.ShoppingCartRequestDto;
import org.example.Service.ShoppingCartService;
import org.example.ShoppingCart;
import org.example.grpc.ProductClientService;
import org.example.grpc.UserClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class ShoppingCartController {
    private final ProductClientService productClientService;
    private final ShoppingCartService shoppingCartService;


    //@GetMapping("/hello/{productId}")
    //public String sayHello(@PathVariable String productId) {
    //    System.out.println("getit");
   //     return productClientService.getProduct(productId);
    //}

    //@GetMapping("/email/{email}")
    //public Integer getUserId(@PathVariable String email) {
    //    System.out.println("getit");
    //    return shoppingCartService.getUserId(email);
    //}

    @PostMapping("/defaultShoppingCart")
    public ShoppingCart createShoppingCart(@RequestBody ShoppingCartRequestDto shoppingCartRequestDto){
        return shoppingCartService.createUserShoppingCart(shoppingCartRequestDto.getEmail());
    }

    @PostMapping("/basketItem")
    public BasketItemResponseDto addItem(@RequestBody BasketItemRequestDto basketItemRequestDto){
        return shoppingCartService.addBasketItem(basketItemRequestDto);
    }

    @DeleteMapping("/basketItem")
    public void deleteItem(@RequestBody BasketItemRequestDto basketItemRequestDto){
        shoppingCartService.deleteBasketItem(basketItemRequestDto);
    }

}
