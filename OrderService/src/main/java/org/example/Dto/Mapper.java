package org.example.Dto;

import org.example.OrderItem;
import org.example.Orders;
import org.springframework.stereotype.Component;
import product.ListReduceStockRequestGrpc;
import product.ReduceStockRequestGrpc;
import product.ReduceStockResponseGrpc;
import shopping_cart.BasketItemListResponseGrpc;
import shopping_cart.BasketItemResponseGrpc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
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

    public Orders toOrder(BasketItemListResponseGrpc grpcResponse) {
        if (grpcResponse == null) {
            return null;
        }
        Orders parentOrder = new Orders();
        List<OrderItem> orderItems = grpcResponse.getItemsList().stream()
                .map(grpcItem -> basketListReponseGrpcToOrderItem(grpcItem, parentOrder))
                .collect(Collectors.toList());

        parentOrder.setOrderItems(orderItems);
        BigDecimal total = orderItems.stream()
                .map(item -> item.getPricePerUnit().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        parentOrder.setGrandTotal(total);
        return parentOrder;
    }

    public OrderItem basketListReponseGrpcToOrderItem(BasketItemResponseGrpc basketItemResponseGrpc, Orders parentOrder){
        OrderItem item = new OrderItem();

        // --- Map Product & Snapshot Data ---
        item.setProductId(basketItemResponseGrpc.getProductId());
        item.setImageUrl(basketItemResponseGrpc.getImageUrl());
        item.setQuantity(basketItemResponseGrpc.getQuantity());

        // Convert gRPC double to BigDecimal for precision
        item.setPricePerUnit(BigDecimal.valueOf(basketItemResponseGrpc.getPrice()));

        String productName = basketItemResponseGrpc.getName();
        String variantName = basketItemResponseGrpc.getVariantName();
        if (variantName != null && !variantName.trim().isEmpty()) {
            productName = String.format("%s (%s)", productName, variantName);
        }
        item.setProductName(productName);

        item.setOrders(parentOrder);

        return item;
    }
    public ListReduceStockRequestGrpc toListReduceStockRequestGrpc(Orders orders){
        List<ReduceStockRequestGrpc> reduceStockRequestGrpcs = new ArrayList<>();

        List<OrderItem> orderItems = orders.getOrderItems().stream().toList();
        for(OrderItem orderItem: orderItems){
            ReduceStockRequestGrpc reduceStockRequestGrpc = ReduceStockRequestGrpc.newBuilder()
                    .setProductVariantId(String.valueOf(orderItem.getProductId()))
                    .setAmount(orderItem.getQuantity())
                    .build();
            reduceStockRequestGrpcs.add(reduceStockRequestGrpc);
        }
        return ListReduceStockRequestGrpc.newBuilder()
                .addAllItems(reduceStockRequestGrpcs)
                .build();
    }
}
