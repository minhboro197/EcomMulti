package org.example.Controller;

import lombok.RequiredArgsConstructor;
import org.example.Dto.OrderItemRequestDto;
import org.example.Service.OrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import shopping_cart.BasketItemListResponseGrpc;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @GetMapping
    public String getShoppingCartItem(@RequestBody OrderItemRequestDto orderItemRequestDto){
        BasketItemListResponseGrpc basketItemListResponseGrpc = orderService.testGetShoppingCartItem(orderItemRequestDto.getEmail(), orderItemRequestDto.getProductId());
        if(basketItemListResponseGrpc != null){
            return basketItemListResponseGrpc.getItemsList().toString();
        }
        return "no";

    }
    @GetMapping("/testkafka")
    public void sendOrder(){
        orderService.sendOrderCreated("order create sent from order service");
    }
}
