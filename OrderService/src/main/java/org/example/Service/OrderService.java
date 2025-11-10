package org.example.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import order.GetPaymentCompleteResponseGrpc;
import order.GetPaymentRefResponseGrpc;
import org.example.Dto.Mapper;
import org.example.Grpc.ProductClientService;
import org.example.Grpc.ShoppingCartClientService;
import org.example.Grpc.UserClientService;
import org.example.Grpc.UserInfo;
import org.example.Kafka.OrderProducer;
import org.example.Orders;
import org.example.Repository.OrderItemRepository;
import org.example.Repository.OrderRepository;
import org.springframework.stereotype.Service;
import product.ListReduceStockRequestGrpc;
import shopping_cart.BasketItemListResponseGrpc;
import shopping_cart.DeleteResult;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final Mapper mapper;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductClientService productClientService;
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
            DeleteResult deleteResult = shoppingCartClientService.deleteShoppingCartItem(email,productIds);
            if(deleteResult.getResult().equals("succeed")){
                Orders userOrder = mapper.toOrder(basketItems);
                userOrder.setUserId(userInfo.getUserId());
                userOrder.setAddress(userInfo.getAddress());
                userOrder.setOrderStatus(Orders.OrderStatus.PROCESSING);
                Orders savedOrder;
                ListReduceStockRequestGrpc listReduceStockRequestGrpc = mapper.toListReduceStockRequestGrpc(userOrder);
                System.out.println(listReduceStockRequestGrpc.getItemsList().get(0).toString());
                if(productClientService.reduceStock(listReduceStockRequestGrpc).getResult().equals("succeed")){
                    try{
                        savedOrder = orderRepository.save(userOrder);

                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    orderProducer.sendOrderCreated(savedOrder.getId());
                    return savedOrder;
                }else{
                    System.out.println("failed");
                    throw new IllegalArgumentException("Out of stock");
                }
            }
        }
        return null;
    }
    public GetPaymentRefResponseGrpc setPaymentReference(Integer orderId, String paymentReference){
        Orders order = orderRepository.findById(orderId).orElseThrow(()-> new EntityNotFoundException("No order found"));
        order.setPaymentReference(paymentReference);
        try{
            orderRepository.save(order);
            return GetPaymentRefResponseGrpc.newBuilder().setResult("succeed").build();
        } catch (Exception e) {
            return GetPaymentRefResponseGrpc.newBuilder().setResult("failed").build();
        }
    }

    public GetPaymentCompleteResponseGrpc setPaymentComplete(String paymentReference, String transactionNo){
        Orders order = orderRepository.findByPaymentReference(paymentReference).orElseThrow(()-> new EntityNotFoundException("No order found"));
        order.setTransactionNo(transactionNo);
        order.setOrderStatus(Orders.OrderStatus.CONFIRMED);
        try{
            orderRepository.save(order);
            return GetPaymentCompleteResponseGrpc.newBuilder().setResult("succeed").build();
        } catch (Exception e) {
            return GetPaymentCompleteResponseGrpc.newBuilder().setResult("failed").build();
        }
    }
}
