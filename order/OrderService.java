package com.shopsphere.shopsphere.order;


import com.shopsphere.shopsphere.dto.OrderRequestDTO;
import com.shopsphere.shopsphere.dto.OrderResponseDTO;

import java.util.List;

public interface OrderService {

    OrderResponseDTO placeOrder(OrderRequestDTO orderRequestDTO,Integer userId);
    List<OrderResponseDTO> getAllOrders(Integer userId);
    OrderResponseDTO getOrderById(Integer orderId,Integer userId);
    OrderResponseDTO cancelOrder(Integer orderId,Integer userId);
}
