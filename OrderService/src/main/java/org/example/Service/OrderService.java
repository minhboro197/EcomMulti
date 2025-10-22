package org.example.Service;

import lombok.RequiredArgsConstructor;
import org.example.Repository.OrderItemRepository;
import org.example.Repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {


    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderItem addOrderItem(OrderItemRequestDTO orderItemRequestDTO){
        OrderItem orderItem = orderMapper.toOrderItemEntity(orderItemRequestDTO,null);
        //if(orderRepository.findByProductId())
        return orderItemRepository.save(orderItem);
    }
}
