package com.shopsphere.shopsphere.order;

import com.shopsphere.shopsphere.address.Address;
import com.shopsphere.shopsphere.address.AddressRepository;
import com.shopsphere.shopsphere.cart.Cart;
import com.shopsphere.shopsphere.cart.CartItem;
import com.shopsphere.shopsphere.cart.CartItemRepository;
import com.shopsphere.shopsphere.cart.CartRepository;
import com.shopsphere.shopsphere.dto.OrderItemResponseDTO;
import com.shopsphere.shopsphere.dto.OrderRequestDTO;
import com.shopsphere.shopsphere.dto.OrderResponseDTO;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.shopsphere.model.Product;
import com.shopsphere.shopsphere.repository.ProductRepository;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService{

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public OrderServiceImpl(OrderRepository orderRepository,OrderItemRepository orderItemRepository,CartRepository cartRepository,CartItemRepository cartItemRepository,ProductRepository productRepository,AddressRepository addressRepository,UserRepository userRepository){
        this.orderRepository=orderRepository;
        this.orderItemRepository=orderItemRepository;
        this.cartItemRepository=cartItemRepository;
        this.cartRepository=cartRepository;
        this.productRepository=productRepository;
        this.addressRepository=addressRepository;
        this.userRepository=userRepository;

    }

    @Override
    @Transactional
    public OrderResponseDTO placeOrder(OrderRequestDTO orderRequestDTO, Integer userId) {
        User user=userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("User not found"));

        Address address=addressRepository.findByIdAndUserId(orderRequestDTO.getAddressId(),userId).orElseThrow(()->new ResourceNotFoundException("Address not found"));

        Cart cart=cartRepository.findByUser_Id(userId).orElseThrow(()->new ResourceNotFoundException("Cart Not Found"));

        List<CartItem> cartItems=cartItemRepository.findByCartId(cart.getId());

        if(cartItems.isEmpty()){
            throw new IllegalArgumentException("Cannot place order with an empty cart");
        }

        Order order=new Order();
        order.setUser(user);

        order.setShippingAddress(String.join(",",
                address.getAddressLine(),
                address.getCity(),
                address.getState(),
                address.getCountry(),
                address.getPincode()
                ));

        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        order.setTotalAmount(BigDecimal.ZERO);

        BigDecimal totalAmount=BigDecimal.ZERO;

        for(CartItem cartItem:cartItems){
            Product product=productRepository.findById(cartItem.getProduct().getId()).orElseThrow(()->new ResourceNotFoundException("Product Not Found"));
            Integer quantity=cartItem.getQuantity();
            if(quantity==null||quantity<=0){
                throw new IllegalArgumentException("Invalid Product quantity");
            }
            if(product.getStockQuantity()<quantity){
                throw new IllegalArgumentException("Insufficient Stock for product:"+product.getName());
            }

            BigDecimal price=product.getPrice();

            BigDecimal subTotal=price.multiply(BigDecimal.valueOf(quantity));

            OrderItem orderItem=new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setPrice(price);
            orderItem.setSubTotal(subTotal);

            order.getOrderItems().add(orderItem);

            totalAmount=totalAmount.add(subTotal);



            product.setStockQuantity(
                    product.getStockQuantity() - quantity
            );
            productRepository.save(product);
        }
        order.setTotalAmount(totalAmount);
        Order savedOrder=orderRepository.save(order);

        cartItemRepository.deleteAll();
        OrderResponseDTO response=new OrderResponseDTO();
        response.setOrderId(savedOrder.getId());
        response.setTotalAmount(savedOrder.getTotalAmount());
        response.setOrderStatus(savedOrder.getOrderStatus());
        response.setOrderDate(savedOrder.getOrderDate());
        response.setShippingAddress(savedOrder.getShippingAddress());

        List<OrderItemResponseDTO> responseItems=savedOrder.getOrderItems()
                .stream()
                .map(item->{
                    OrderItemResponseDTO itemDTO=new OrderItemResponseDTO();
                    itemDTO.setProductId(item.getProduct().getId());
                    itemDTO.setProductName(item.getProduct().getName());
                    itemDTO.setQuantity(item.getQuantity());
                    itemDTO.setPrice(item.getPrice());
                    itemDTO.setSubTotal(item.getSubTotal());

                    return itemDTO;

                }).toList();
        response.setOrderItemsList(responseItems);

        return response;
    }

    @Override
    public List<OrderResponseDTO> getAllOrders(Integer userId) {

       List<Order> orders=orderRepository.findByUser_Id(userId);
        return orders.stream().map(order->{
            OrderResponseDTO response=new OrderResponseDTO();
            response.setOrderId(order.getId());
            response.setTotalAmount(order.getTotalAmount());
            response.setOrderStatus(order.getOrderStatus());
            response.setOrderDate(order.getOrderDate());
            response.setShippingAddress(order.getShippingAddress());

          List<OrderItemResponseDTO> orderItems=order.getOrderItems().stream().map(item->{
              OrderItemResponseDTO itemResponse = new OrderItemResponseDTO();

              itemResponse.setProductId(item.getProduct().getId());
              itemResponse.setProductName(item.getProduct().getName());
              itemResponse.setQuantity(item.getQuantity());
              itemResponse.setPrice(item.getPrice());
              itemResponse.setSubTotal(item.getSubTotal());

              return itemResponse;

          }).toList();
            response.setOrderItemsList(orderItems);
            return response;
        }).toList();
    }

    @Override
    public OrderResponseDTO getOrderById(Integer orderId, Integer userId) {

        Order order=orderRepository.findByIdAndUser_Id(orderId,userId).orElseThrow(()->new ResourceNotFoundException("Order Not Found"));



        OrderResponseDTO response=new OrderResponseDTO();


        response.setOrderId(order.getId());
        response.setShippingAddress(order.getShippingAddress());
        response.setOrderDate(order.getOrderDate());
        response.setOrderStatus(order.getOrderStatus());
        response.setTotalAmount(order.getTotalAmount());

        List<OrderItemResponseDTO> orderItem=order.getOrderItems()
                .stream()
                .map(item->{
                        OrderItemResponseDTO itemResponse=new OrderItemResponseDTO();

                        itemResponse.setProductId(item.getId());
                        itemResponse.setProductName(item.getProduct().getName());
                        itemResponse.setQuantity(item.getQuantity());
                        itemResponse.setSubTotal(item.getSubTotal());

                        return itemResponse;

                        }
                        ).toList();

            response.setOrderItemsList(orderItem);

        return response;
    }

    @Override
    @Transactional
    public OrderResponseDTO cancelOrder(Integer orderId, Integer userId) {

        // 1. Find order and verify ownership
        Order order = orderRepository.findByIdAndUser_Id(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order Not Found"));

        // 2. Validate order status
        if (order.getOrderStatus() != OrderStatus.PENDING &&
                order.getOrderStatus() != OrderStatus.CONFIRMED) {

            throw new RuntimeException("Order cannot be cancelled");
        }

        // 3. Restore product stock
        for (OrderItem item : order.getOrderItems()) {

            Product product = item.getProduct();

            Integer currentStock = product.getStockQuantity();
            Integer purchasedQuantity = item.getQuantity();

            Integer restoredStock = currentStock + purchasedQuantity;

            product.setStockQuantity(restoredStock);

            productRepository.save(product);
        }

        // 4. Update order status
        order.setOrderStatus(OrderStatus.CANCELLED);

        // 5. Save updated order
        Order savedOrder = orderRepository.save(order);

        // 6. Create response DTO
        OrderResponseDTO response = new OrderResponseDTO();

        response.setOrderId(savedOrder.getId());
        response.setOrderStatus(savedOrder.getOrderStatus());
        response.setTotalAmount(savedOrder.getTotalAmount());
        response.setOrderDate(savedOrder.getOrderDate());
        response.setShippingAddress(savedOrder.getShippingAddress());

        // 7. Convert order items into DTOs
        List<OrderItemResponseDTO> itemResponse = savedOrder.getOrderItems()
                .stream()
                .map(item -> {

                    OrderItemResponseDTO itemDTO = new OrderItemResponseDTO();

                    itemDTO.setProductId(item.getProduct().getId());
                    itemDTO.setProductName(item.getProduct().getName());
                    itemDTO.setQuantity(item.getQuantity());
                    itemDTO.setPrice(item.getPrice());
                    itemDTO.setSubTotal(item.getSubTotal());

                    return itemDTO;
                })
                .toList();

        response.setOrderItemsList(itemResponse);

        // 8. Return response
        return response;
    }
}
