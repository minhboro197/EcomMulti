package org.example.Service;

import lombok.RequiredArgsConstructor;
import org.example.Grpc.ShoppingCartClientService;
import org.example.Repository.OrderItemRepository;
import org.example.Repository.OrderRepository;
import org.springframework.stereotype.Service;
import shopping_cart.BasketItemListResponseGrpc;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ShoppingCartClientService shoppingCartClientService;

    //public OrderItem addOrderItem(OrderItemRequestDTO orderItemRequestDTO){
    //    OrderItem orderItem = orderMapper.toOrderItemEntity(orderItemRequestDTO,null);
    //    //if(orderRepository.findByProductId())
    //    return orderItemRepository.save(orderItem);
    //}
    public BasketItemListResponseGrpc testGetShoppingCartItem(String email, List<Integer> productIds){
        return shoppingCartClientService.getShoppingCartItem(email, productIds);
    }

}
