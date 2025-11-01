package org.example.Controller;

import lombok.RequiredArgsConstructor;
import org.example.Dto.OrderItemRequestDto;
import org.example.Orders;
import org.example.Service.OrderService;
import org.springframework.web.bind.annotation.*;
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

    @PostMapping
    public Orders placeAnOrder(@RequestBody OrderItemRequestDto orderItemRequestDto){
        return orderService.placeAnOrder(orderItemRequestDto.getEmail(), orderItemRequestDto.getProductId());
    }

    //@GetMapping("/testkafka")
   // public void sendOrder(){
    //    orderService.sendOrderCreated("order create sent from order service");
    //}
}
