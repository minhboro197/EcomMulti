package org.example.Controller;

import lombok.RequiredArgsConstructor;
import org.example.Dto.OrderItemRequestDto;
import org.example.Orders;
import org.example.Service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopping_cart.BasketItemListResponseGrpc;

import java.util.Map;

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
    public ResponseEntity<?> placeAnOrder(@RequestBody OrderItemRequestDto orderItemRequestDto){
        try{
            Orders order = orderService.placeAnOrder(orderItemRequestDto.getEmail(), orderItemRequestDto.getProductId());
            if(order != null){
                return ResponseEntity.ok(order);
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Out of stock"));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", "Failed to place order"));
    }

    //@GetMapping("/testkafka")
   // public void sendOrder(){
    //    orderService.sendOrderCreated("order create sent from order service");
    //}
}
