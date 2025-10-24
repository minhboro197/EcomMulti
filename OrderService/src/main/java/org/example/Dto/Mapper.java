package org.example.Dto;

import org.example.Order;
import org.example.OrderItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class Mapper {
    /*
    private final ProductRepository productRepository; // COUPLING

    public Order toOrderEntity(OrderRequestDto orderRequestDTO, Users user){
        Order order = new Order();
        order.setOrderStatus(Order.OrderStatus.valueOf(orderRequestDTO.getOrderStatus()));
        order.setUserOrder(user);
        if(orderRequestDTO.getItems() != null){
            List<OrderItem> orderItems = orderRequestDTO.getItems().stream()
                    .map(itemDto -> toOrderItemEntity(itemDto,order))
                    .collect(Collectors.toList());
            order.setOrderItems(orderItems);
        }
        BigDecimal grandTotal = order.getOrderItems().stream()
                .map(OrderItem::getPricePerUnit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setGrandTotal(grandTotal);
        return order;
    }

    public OrderItem toOrderItemEntity(OrderItemRequestDto orderItemRequestDTO, Order order){
        Products product = productRepository.findById(orderItemRequestDTO.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + orderItemRequestDTO.getProductId()));
        
        OrderItem orderItem = new OrderItem();
        orderItem.setProducts(product);
        orderItem.setImageUrl(product.getProductVariants().get(0).getProductImageList().get(0).getImageUrl());
        orderItem.setOrder(order);
        orderItem.setProductName(product.getName());
        orderItem.setPricePerUnit(product.getPrice());
        return orderItem;
    }
     */
}
