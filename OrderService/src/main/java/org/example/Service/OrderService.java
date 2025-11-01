package org.example.Service;

import lombok.RequiredArgsConstructor;
import org.example.Dto.Mapper;
import org.example.Grpc.ShoppingCartClientService;
import org.example.Grpc.UserClientService;
import org.example.Grpc.UserInfo;
import org.example.Kafka.OrderProducer;
import org.example.Orders;
import org.example.Repository.OrderItemRepository;
import org.example.Repository.OrderRepository;
import org.springframework.stereotype.Service;
import shopping_cart.BasketItemListResponseGrpc;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final Mapper mapper;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ShoppingCartClientService shoppingCartClientService;
    private final UserClientService userClientService;
    private final OrderProducer orderProducer;

    //public OrderItem addOrderItem(OrderItemRequestDTO orderItemRequestDTO){
    //    OrderItem orderItem = orderMapper.toOrderItemEntity(orderItemRequestDTO,null);
    //    //if(orderRepository.findByProductId())
    //    return orderItemRepository.save(orderItem);
    //}
    public BasketItemListResponseGrpc testGetShoppingCartItem(String email, List<Integer> productIds){
        return shoppingCartClientService.getShoppingCartItem(email, productIds);
    }

    public Orders placeAnOrder(String email, List<Integer> productIds){
        UserInfo userInfo = userClientService.getUserId(email);
        BasketItemListResponseGrpc basketItems = shoppingCartClientService.getShoppingCartItem(email, productIds);
        if(basketItems.getItemsList() != null){
            Orders userOrder = mapper.toOrder(basketItems);
            userOrder.setUserId(userInfo.getUserId());
            userOrder.setAddress(userInfo.getAddress());
            userOrder.setOrderStatus(Orders.OrderStatus.PROCESSING);
            Orders savedOrder = new Orders();
            try{
                savedOrder = orderRepository.save(userOrder);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            orderProducer.sendOrderCreated(savedOrder.getId());
            return savedOrder;
        }
        return null;
    }
}
